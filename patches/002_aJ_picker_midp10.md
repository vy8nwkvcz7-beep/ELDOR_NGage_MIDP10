# Patch 002 — replace aJ ImageItem picker with MIDP 1.0 List

## Exact target
Method:
`private void a(int, String, String, String, String, String, Vector, int)`

## Original behavior confirmed from bytecode
The method creates:
- editor Form `s` with TextField `t`
- secondary Form `bd`
- handler `new aI(this)`
- one empty ITEM command
- for each element in the supplied Vector:
  - if `be`: use `be.b` as Image and `be.a` as token/text
  - if `bB`: use inherited `be.b` and `be.a`
  - construct 5-arg `ImageItem`
  - call `setDefaultCommand(...)`
  - call `setItemCommandListener(aI)`
  - append item to `bd`

## MIDP 1.0 replacement
Replace `bd` Form with a List:
```java
List picker = new List("", List.IMPLICIT);
Vector pickerValues = new Vector();
```

For each `be` or `bB` element:
```java
picker.append(obj.a, obj.b);
pickerValues.addElement(obj.a);
```

Then:
```java
aI handler = new aI(this, picker, pickerValues);
picker.addCommand(new Command(backLabel, Command.BACK, 0));
picker.setCommandListener(handler);
```

Do NOT call `List.setSelectCommand()`; MIDP 1.0 already exposes `List.SELECT_COMMAND` for an IMPLICIT list.

## Result
This removes from this UI path:
- 5-argument MIDP 2.0 ImageItem constructor
- Item.setDefaultCommand()
- Item.setItemCommandListener()
- ItemCommandListener

## Scope rule
Do not touch networking, rendering, or any other aJ methods in this patch.
