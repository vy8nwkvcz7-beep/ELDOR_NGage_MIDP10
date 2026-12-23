# Patch 008 — replace List.setSelectCommand for MIDP 1.0

## Verified bytecode
`List.setSelectCommand(Command)` occurs exactly once in `aJ.class`.

The original code:
```java
be.setCommandListener(this);
be.setSelectCommand(bf);
be.addCommand(bg);
```

The existing `commandAction(Command, Displayable)` compares the incoming command object directly with field `bf` and then processes `be.getSelectedIndex()`.

## MIDP 1.0 replacement
Replace:
```java
be.setSelectCommand(bf);
```
with:
```java
be.addCommand(bf);
```

Keep:
```java
be.setCommandListener(this);
be.addCommand(bg);
```

## Behavioral difference
On MIDP 2.0, `bf` is the List select command.
On the first MIDP 1.0 build, `bf` becomes an ordinary softkey command.

This is acceptable for boot/compatibility testing because `commandAction()` already handles the exact `bf` object and reads the selected List index.

## Scope
Do not rewrite commandAction yet.
