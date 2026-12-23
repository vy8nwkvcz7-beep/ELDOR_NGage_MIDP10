# ELDOR N-Gage MIDP 1.0 Port — Status

## Target
- Device: Nokia N-Gage
- Platform: Symbian 6.1
- Java: CLDC 1.0 / MIDP 1.0
- Screen: 176x208

## Base client
- File: Eldor_N_176x208-test.jar
- Source profile: MIDP 2.0
- Configuration: CLDC 1.0

## Current goal
Get the client to start and reach the main UI on N-Gage before restoring networking.

## Next task
Port the small UI handler `aI.class` away from MIDP 2.0 `ItemCommandListener`. `aI` implements both `CommandListener` and `ItemCommandListener`; the MIDP 2.0 item callback appends an `ImageItem` alt-text value into TextField `aJ.t`, then returns to Form `aJ.s`. The corresponding item commands are created in `aJ.class` with `Item.setDefaultCommand()` and `Item.setItemCommandListener()`. This is the first isolated blocker to replace.

## Known MIDP 2.0 blockers
- [~] SocketConnection (HTTP relay replacement implemented)
- [~] ItemCommandListener
- [~] Item.setDefaultCommand()
- [~] Item.setItemCommandListener()
- [~] Image.createRGBImage()
- [~] Image.getRGB()
- [~] Graphics.drawRegion()
- [~] Canvas.setFullScreenMode()
- [~] MIDlet.platformRequest()
- [~] List.setSelectCommand()

## Workflow
Work on one blocker or one file at a time.
After each meaningful change, update this file.


## Progress
- Patch 001 designed: replace clickable ImageItems with a MIDP 1.0 List + CommandListener. See `patches/001_item_commands_midp10.md`.

- Patch 002 mapped exactly to `aJ.a(int,String,String,String,String,String,Vector,int)`: replace clickable ImageItems with `List.IMPLICIT`; avoid `List.setSelectCommand()` for MIDP 1.0.

- Patch 003: exact bytecode-backed reconstruction added as `src/aJ_picker_midp10.java`; `bd` can be changed from `Form` to `List` in the identified path.

- Patch 004: verified four `Canvas.setFullScreenMode(true)` calls in `aJ.class`; remove them for MIDP 1.0. Target screen remains 176x208.

- Patch 005: verified one `MIDlet.platformRequest(hx)` call in `aJ.an()`; remove it and keep the surrounding transition/exit logic.

- Patch 006: `Graphics.drawRegion()` exists only in `m`, `bk`, `ax`. Added `CompatGraphics.drawRegion()` MIDP 1.0 shim; transform=0 is supported exactly, non-zero transforms deferred until first runtime test.

- Patch 007: `Image.getRGB()` + `Image.createRGBImage()` are confined to `Q`, `bk`, `aJ`. Added `CompatImage` based on Nokia `DirectGraphics`/`DirectUtils`; exact call replacements mapped.

- Patch 008: single `List.setSelectCommand(bf)` call mapped to MIDP 1.0 `be.addCommand(bf)`; existing commandAction already handles the exact command object.
- Residual scan saved to `docs/midp20_residual_scan.md`. Main known profile-level blocker now: `SocketConnection` in `E.class`; MMAPI is a separate platform compatibility check.

- Patch 009: original `E.class` fully mapped. Added `E_midp10_boot.java`, preserving public API but removing all `SocketConnection` linkage for the first boot build. Connection returns failure code 1; networking intentionally disabled.
- N-Gage platform notes added: MMAPI/JSR-135 is supported by the target platform, so audio is no longer considered a pre-build blocker.

- Patch 010: full MIDP 1.0 network transport implemented as HTTP long-poll relay. `E_midp10_http.java` preserves original packet framing and public API; `relay/server.py` maintains persistent TCP to Eldor. Upstream `194.31.52.149:19900` currently refuses TCP connections, so live login awaits an available/updated upstream endpoint.
