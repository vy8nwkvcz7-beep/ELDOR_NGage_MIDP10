# Patch 004 — remove Canvas.setFullScreenMode for MIDP 1.0

## Verified bytecode
`aJ.class` contains four calls to:
```java
Canvas.setFullScreenMode(true)
```

They occur in UI transitions and initialization.

## MIDP 1.0 action
Remove all four calls.

Do not replace them with another MIDP API.

The surrounding logic already calls:
```java
Display.setCurrent(canvas)
```
so screen switching remains intact.

During initialization the code reads `Displayable.getHeight()` after the fullscreen call and clamps the stored height to at least 208. N-Gage target resolution is 176x208, so removing fullscreen mode is acceptable for the first compatibility build.

## Scope
Only remove `setFullScreenMode(true)`.
Do not modify rendering coordinates yet.

## Status
Ready to apply when full `aJ.java` reconstruction/decompilation is available.
