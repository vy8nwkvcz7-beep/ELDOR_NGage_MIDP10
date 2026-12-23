# MIDP 2.0 residual scan — after planned patches 001-008

## Explicit MIDP 2.0 profile blockers found in original JAR
- ItemCommandListener — mapped for removal (patches 001-003)
- Item.setDefaultCommand — mapped for removal
- Item.setItemCommandListener — mapped for removal
- 5-argument ImageItem path — mapped for replacement
- Canvas.setFullScreenMode — mapped for removal (patch 004)
- MIDlet.platformRequest — mapped for removal (patch 005)
- Graphics.drawRegion — compatibility shim prepared (patch 006)
- Image.getRGB — compatibility shim prepared (patch 007)
- Image.createRGBImage — compatibility shim prepared (patch 007)
- List.setSelectCommand — mapped to addCommand (patch 008)

## Remaining major blocker
### SocketConnection
Found in `E.class`.

This is the remaining explicit MIDP 2.0 networking dependency in the scanned blocker set and will require a separate network compatibility strategy.

## Additional compatibility risk
The JAR references `javax.microedition.media` / MMAPI classes in:
- `aJ.class`
- `aa.class`
- `aj.class`

This is not itself a MIDP 2.0 profile API, but it is an optional Java ME API and must be validated against the original N-Gage Java environment before the first device build. Do not remove audio yet.

## Current conclusion
After applying patches 001-008, networking via SocketConnection is the main known profile-level blocker before a MIDP 1.0 compilation attempt. MMAPI remains a platform-availability check.
