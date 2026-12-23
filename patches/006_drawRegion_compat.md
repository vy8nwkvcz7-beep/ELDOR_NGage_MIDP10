# Patch 006 — Graphics.drawRegion compatibility shim

## Scan result
`Graphics.drawRegion()` is referenced by only three classes:
- `m.class`
- `bk.class`
- `ax.class`

The mapped calls use anchor value 20 (`Graphics.LEFT | Graphics.TOP`).

## First-build strategy
Avoid rewriting rendering code in three places.

Add:
`src/CompatGraphics.java`

Then replace calls of:
```java
g.drawRegion(src, sx, sy, w, h, transform, x, y, anchor);
```
with:
```java
CompatGraphics.drawRegion(g, src, sx, sy, w, h, transform, x, y, anchor);
```

## Implementation
For `transform == 0`, emulate drawRegion using:
1. save current clip;
2. clip to destination rectangle;
3. draw the whole image offset by `-sx/-sy`;
4. restore the previous clip.

This uses MIDP 1.0 APIs only.

## Non-zero transform
`bk.class` has at least one call where the transform is supplied dynamically.

For the first boot build the helper intentionally falls back to untransformed drawing. This removes the MIDP 2.0 linkage and lets us discover whether transformed sprites are needed before the first screen.

If they are needed, map the transform constants later with Nokia `DirectGraphics` as a separate patch.

## Why this is economical
One compatibility function replaces the same MIDP 2.0 API in three classes and postpones transformation work until runtime proves it necessary.
