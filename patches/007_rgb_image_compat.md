# Patch 007 — Image.createRGBImage/getRGB Nokia UI compatibility

## Verified scan
Both MIDP 2.0 RGB image APIs occur only in:
- `Q.class`
- `bk.class`
- `aJ.class`

Each of those classes uses both:
- `Image.getRGB(...)`
- `Image.createRGBImage(...)`

## Compatibility helper
Added:
`src/CompatImage.java`

It uses Nokia UI API, which the Eldor client already depends on:
- `DirectUtils.createImage(...)`
- `DirectUtils.getDirectGraphics(...)`
- `DirectGraphics.getPixels(...)`
- `DirectGraphics.drawPixels(...)`
- `DirectGraphics.TYPE_INT_8888_ARGB`

Nokia UI API explicitly provides raw pixel access and mutable transparent images for MIDP 1.0 devices.

## Required call replacements

Replace:
```java
image.getRGB(dst, offset, scanlength, x, y, w, h);
```
with:
```java
CompatImage.getRGB(image, dst, offset, scanlength, x, y, w, h);
```

Replace:
```java
Image.createRGBImage(data, w, h, alpha)
```
with:
```java
CompatImage.createRGBImage(data, w, h, alpha)
```

## Implementation note
Nokia DirectGraphics reads pixels from a Graphics context. For an arbitrary source Image, the helper first draws it onto a transparent mutable image and then reads the requested region from that graphics context.

This costs temporary memory, but it is intentionally chosen for the first boot build because it requires the least invasive code change.

## Exact original locations
- `Q.class`: one getRGB call, one createRGBImage call.
- `bk.class`: two getRGB calls, one createRGBImage call.
- `aJ.class`: one getRGB call, one createRGBImage call in the mapped image-processing routine.

## Scope
Do not optimize memory or pixel format yet. First objective is MIDP 1.0 compatibility and boot.
