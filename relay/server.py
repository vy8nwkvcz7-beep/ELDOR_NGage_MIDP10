#!/usr/bin/env python3
"""
Eldor MIDP 1.0 HTTP <-> TCP relay.

This is deliberately NOT a general-purpose proxy:
- fixed upstream Eldor server
- secret key required
- short-lived random session ids
"""

import os
import socket
import secrets
import threading
import time
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import urlparse, parse_qs

LISTEN_HOST = os.environ.get("LISTEN_HOST", "0.0.0.0")
LISTEN_PORT = int(os.environ.get("PORT", "8080"))

RELAY_KEY = os.environ.get("RELAY_KEY", "CHANGE_ME")
ELDOR_HOST = os.environ.get("ELDOR_HOST", "194.31.52.149")
ELDOR_PORT = int(os.environ.get("ELDOR_PORT", "19900"))

MAX_POST = 65536
POLL_WAIT = 12.0
SESSION_IDLE = 120.0


class Session:
    def __init__(self):
        self.sock = socket.create_connection((ELDOR_HOST, ELDOR_PORT), timeout=10)
        self.sock.settimeout(1.0)
        self.lock = threading.Lock()
        self.cv = threading.Condition(self.lock)
        self.buffer = bytearray()
        self.closed = False
        self.last_seen = time.time()
        self.reader = threading.Thread(target=self._reader, daemon=True)
        self.reader.start()

    def _reader(self):
        try:
            while not self.closed:
                try:
                    data = self.sock.recv(8192)
                except socket.timeout:
                    continue
                if not data:
                    break
                with self.cv:
                    self.buffer.extend(data)
                    self.last_seen = time.time()
                    self.cv.notify_all()
        except OSError:
            pass
        finally:
            self.close()

    def send(self, data):
        with self.lock:
            if self.closed:
                raise OSError("session closed")
            self.sock.sendall(data)
            self.last_seen = time.time()

    def poll(self, limit=8192):
        deadline = time.time() + POLL_WAIT
        with self.cv:
            while not self.buffer and not self.closed:
                remaining = deadline - time.time()
                if remaining <= 0:
                    break
                self.cv.wait(remaining)

            n = min(limit, len(self.buffer))
            data = bytes(self.buffer[:n])
            del self.buffer[:n]
            self.last_seen = time.time()
            return data

    def close(self):
        with self.cv:
            if self.closed:
                return
            self.closed = True
            try:
                self.sock.shutdown(socket.SHUT_RDWR)
            except OSError:
                pass
            try:
                self.sock.close()
            except OSError:
                pass
            self.cv.notify_all()


sessions = {}
sessions_lock = threading.Lock()


def get_session(sid):
    with sessions_lock:
        return sessions.get(sid)


def remove_session(sid):
    with sessions_lock:
        s = sessions.pop(sid, None)
    if s:
        s.close()


def janitor():
    while True:
        time.sleep(30)
        cutoff = time.time() - SESSION_IDLE
        stale = []
        with sessions_lock:
            for sid, s in sessions.items():
                if s.closed or s.last_seen < cutoff:
                    stale.append(sid)
        for sid in stale:
            remove_session(sid)


class Handler(BaseHTTPRequestHandler):
    server_version = "EldorRelay/1.0"

    def log_message(self, fmt, *args):
        print("%s - %s" % (self.address_string(), fmt % args))

    def _auth(self):
        return self.headers.get("X-Eldor-Key", "") == RELAY_KEY

    def _reply(self, code, data=b"", content_type="application/octet-stream"):
        self.send_response(code)
        self.send_header("Content-Type", content_type)
        self.send_header("Content-Length", str(len(data)))
        self.send_header("Connection", "close")
        self.end_headers()
        if data:
            self.wfile.write(data)

    def _sid(self):
        q = parse_qs(urlparse(self.path).query)
        return q.get("id", [""])[0]

    def do_POST(self):
        if not self._auth():
            return self._reply(403, b"forbidden", "text/plain")

        path = urlparse(self.path).path

        if path == "/open":
            # Prevent this relay from becoming an open TCP proxy.
            requested_host = self.headers.get("X-Eldor-Host", ELDOR_HOST)
            requested_port = self.headers.get("X-Eldor-Port", str(ELDOR_PORT))
            if requested_host != ELDOR_HOST or requested_port != str(ELDOR_PORT):
                return self._reply(403, b"target denied", "text/plain")

            try:
                s = Session()
            except OSError as ex:
                return self._reply(502, str(ex).encode("ascii", "replace"), "text/plain")

            sid = secrets.token_hex(12)
            with sessions_lock:
                sessions[sid] = s
            return self._reply(200, sid.encode("ascii"), "text/plain")

        sid = self._sid()
        s = get_session(sid)
        if not s:
            return self._reply(404, b"no session", "text/plain")

        if path == "/send":
            try:
                length = int(self.headers.get("Content-Length", "0"))
            except ValueError:
                return self._reply(400, b"bad length", "text/plain")

            if length < 0 or length > MAX_POST:
                return self._reply(413, b"too large", "text/plain")

            data = self.rfile.read(length)
            try:
                s.send(data)
            except OSError:
                remove_session(sid)
                return self._reply(502, b"upstream closed", "text/plain")
            return self._reply(200, b"OK", "text/plain")

        if path == "/close":
            remove_session(sid)
            return self._reply(200, b"OK", "text/plain")

        return self._reply(404, b"not found", "text/plain")

    def do_GET(self):
        if not self._auth():
            return self._reply(403, b"forbidden", "text/plain")

        path = urlparse(self.path).path
        if path != "/poll":
            return self._reply(404, b"not found", "text/plain")

        sid = self._sid()
        s = get_session(sid)
        if not s:
            return self._reply(404, b"no session", "text/plain")

        data = s.poll(8192)
        if s.closed and not data:
            remove_session(sid)
            return self._reply(410, b"", "application/octet-stream")

        return self._reply(200, data, "application/octet-stream")


if __name__ == "__main__":
    if RELAY_KEY == "CHANGE_ME":
        raise SystemExit("Set RELAY_KEY environment variable before starting.")

    threading.Thread(target=janitor, daemon=True).start()
    httpd = ThreadingHTTPServer((LISTEN_HOST, LISTEN_PORT), Handler)
    print("Eldor relay listening on %s:%d -> %s:%d" %
          (LISTEN_HOST, LISTEN_PORT, ELDOR_HOST, ELDOR_PORT))
    httpd.serve_forever()
