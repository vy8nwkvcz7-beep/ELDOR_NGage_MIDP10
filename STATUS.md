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

## Known MIDP 2.0 blockers
- [ ] SocketConnection
- [ ] ItemCommandListener
- [ ] Item.setDefaultCommand()
- [ ] Item.setItemCommandListener()
- [ ] Image.createRGBImage()
- [ ] Image.getRGB()
- [ ] Graphics.drawRegion()
- [ ] Canvas.setFullScreenMode()
- [ ] MIDlet.platformRequest()
- [ ] List.setSelectCommand()

## Workflow
Work on one blocker or one file at a time.
After each meaningful change, update this file.
