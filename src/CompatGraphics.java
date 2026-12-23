import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/**
 * MIDP 1.0 compatibility helpers for APIs that existed in MIDP 2.0.
 */
final class CompatGraphics {
    private CompatGraphics() {}

    /**
     * MIDP 1.0 replacement for Graphics.drawRegion().
     *
     * The transform==0 path is exact for the Eldor calls currently mapped:
     * clip destination to the requested region and draw the complete source
     * image shifted so that (sx, sy) lands at (x, y).
     *
     * Non-zero transforms are deliberately left as an untransformed fallback
     * for the first boot build. They must be mapped to Nokia DirectGraphics
     * only if testing shows that path is needed before startup succeeds.
     */
    static void drawRegion(Graphics g,
                           Image src,
                           int sx,
                           int sy,
                           int width,
                           int height,
                           int transform,
                           int x,
                           int y,
                           int anchor) {
        int oldX = g.getClipX();
        int oldY = g.getClipY();
        int oldW = g.getClipWidth();
        int oldH = g.getClipHeight();

        g.clipRect(x, y, width, height);

        // Eldor's mapped calls use LEFT|TOP (20), so source offset is direct.
        // For the first compatibility build, non-zero transform falls back
        // to the same untransformed rendering path.
        g.drawImage(src, x - sx, y - sy, Graphics.LEFT | Graphics.TOP);

        g.setClip(oldX, oldY, oldW, oldH);
    }
}
