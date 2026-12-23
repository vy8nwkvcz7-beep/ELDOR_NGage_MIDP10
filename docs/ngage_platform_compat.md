# N-Gage platform compatibility notes

## Confirmed target
Original Nokia N-Gage:
- Symbian OS 6.1
- Series 60 Developer Platform 1.0
- CLDC 1.0
- MIDP 1.0
- Nokia UI API
- Mobile Media API (JSR-135)

## Consequences

### SocketConnection
Not available as a standard MIDP 1.0 network API on this Series 60 generation.
The first boot build therefore replaces the original socket transport with a stub.

### MMAPI
The N-Gage platform specification includes Mobile Media API (JSR-135).
Therefore the current `javax.microedition.media` references are not treated as a blocker for the first build.

Audio can remain untouched unless compilation/runtime testing reveals a device-specific issue.
