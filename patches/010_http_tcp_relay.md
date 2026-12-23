# Patch 010 — full MIDP 1.0 networking through HTTP relay

## Why a relay is required
The original N-Gage / Series 60 MIDP 1.0 implementation supports HTTP networking but not standard Java TCP `SocketConnection`.

The original Eldor client uses a persistent TCP socket to:
`194.31.52.149:19900` (from `options.xml`).

## Protocol discovery
Original `E.class` was mapped at bytecode level.

Outgoing frame:
1. serialize Hashtable with `J.a(...)`
2. 4-byte Eldor header
3. 5 random XOR-key bytes
4. XOR header and payload using `s.a(...)`
5. write header + key + payload to TCP

Incoming frame:
1. read 4-byte header
2. read 5-byte XOR key
3. XOR/decode header
4. read payload length
5. read payload
6. XOR/decode payload
7. deserialize with `J.a(...)`
8. deliver to `aU.a(packetId, Hashtable)`

The HTTP relay therefore does NOT reinterpret the Eldor protocol. It forwards raw framed bytes unchanged.

## Architecture

N-Gage MIDP 1.0
    |
    | HTTP POST /open
    | HTTP POST /send
    | HTTP GET  /poll (long poll)
    | HTTP POST /close
    v
Eldor Relay
    |
    | persistent raw TCP
    v
194.31.52.149:19900

## Files
- `src/E_midp10_http.java` — drop-in replacement for original `E.class`
- `src/RelayConfig.java` — relay URL/key
- `relay/server.py` — fixed-target HTTP/TCP relay

## Security
The relay is intentionally restricted to one upstream target and requires `X-Eldor-Key`.
Do not deploy it as an unrestricted TCP proxy.

## Current upstream status
A TCP probe performed during development on 2026-12-23 returned connection refused from `194.31.52.149:19900`.

That means the transport implementation can be completed now, but an end-to-end login cannot succeed until the Eldor upstream accepts TCP connections again or an updated host/port is supplied.

## First deployment requirements
1. Host `relay/server.py` on an internet-reachable machine.
2. Set `RELAY_KEY` to a private random value.
3. Set `RelayConfig.RELAY_BASE` and `RELAY_KEY` to match.
4. Build the MIDP 1.0 client.
