# Patch 003 — exact reconstructed aJ picker method

The bytecode was rechecked against the original JAR.

## Confirmed field usage
`bd` is declared as `Form` in the original class. Outside the picker-construction method, the only relevant use found is passing `bd` to `Display.setCurrent(Displayable)`.

Therefore the port can change:
```java
private Form bd;
```
to:
```java
private List bd;
```
without requiring Form-specific behavior elsewhere in the currently identified path.

## Reconstructed replacement
See `src/aJ_picker_midp10.java`.

## Removed MIDP 2.0 calls in this path
- 5-argument ImageItem constructor
- Item.setDefaultCommand()
- Item.setItemCommandListener()
- ItemCommandListener callback

## Remaining requirement
The reconstructed `aI_midp10.java` and this method must later be integrated into a full decompiled/reconstructed `aJ.java` before compilation.
