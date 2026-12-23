# Patch 009 — replace SocketConnection with boot-build network stub

## Original E.class mapped
Public API:
- `E(aU)`
- `int a(String host, int port)`
- `void a()`
- `void run()`
- `void a(int packetId, Hashtable data)`
- `void b()`

Original network path:
1. `Connector.open("socket://" + host + ":" + port)`
2. cast to `SocketConnection`
3. set socket option
4. start reader thread
5. open InputStream / OutputStream
6. parse framed packets and deliver them to `aU.a(int, Hashtable)`

Return values from connection method:
- 0 = socket + streams opened
- 1 = Connector/socket open failed
- 2 = stream open failed

## N-Gage MIDP 1.0 constraint
Stock Series 60 1.0 MIDP networking does not provide the MIDP 2.0 SocketConnection API.

Therefore the first device build must not reference `SocketConnection` at all.

## First boot strategy
Use `src/E_midp10_boot.java` as replacement `E`.

It preserves all externally visible method signatures but:
- connection always returns 1 (connection failure)
- no thread starts
- send is a no-op
- close/stop only clear internal state

This is intentionally NOT the final online solution.

## Goal
Make the client link/load under MIDP 1.0 and test:
- MIDlet startup
- resources
- UI
- rendering

Networking will be solved after the first successful boot.

## Later online options
Likely candidates:
- HTTP relay/proxy preserving Eldor packet semantics
- native Symbian networking bridge
- Bluetooth bridge to another internet-connected device

Do not choose among these until the MIDP 1.0 client boots.
