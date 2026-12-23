# Patch 005 — remove MIDlet.platformRequest for MIDP 1.0

## Verified bytecode
`MIDlet.platformRequest(String)` occurs exactly once in `aJ.class`, inside private method `an()`.

Relevant original flow:
```
km.a()
km.a.platformRequest(hx)
km.a.sub_22()
```

The platform request result is discarded. The call is wrapped in exception handling, and execution proceeds to `GameMidlet.sub_22()` whether the request succeeds or fails.

## MIDP 1.0 action
Remove only:
```java
km.a.platformRequest(hx);
```

Keep:
```java
km.a();
km.a.sub_22();
```

## Effect
The N-Gage MIDP 1.0 build will no longer try to hand `hx` to the platform (typically a URL or external resource). The surrounding exit/transition behavior remains unchanged.

## Scope
Do not modify `hx`, `an()` input handling, or `GameMidlet.sub_22()` yet.
