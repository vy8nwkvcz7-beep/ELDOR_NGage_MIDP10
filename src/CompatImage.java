import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import com.nokia.mid.ui.DirectGraphics;
import com.nokia.mid.ui.DirectUtils;

/**
 * MIDP 1.0 / Nokia UI API replacements for MIDP 2.0 Image RGB methods.
 */
final class CompatImage {
    private CompatImage() {}

    /**
     * Replacement for Image.createRGBImage(int[], int, int, boolean).
     */
    static Image createRGBImage(int[] rgb,
                                int width,
                                int height,
                                boolean processAlpha) {
        Image out = DirectUtils.createImage(width, height, 0x00000000);
        Graphics g = out.getGraphics();
        DirectGraphics dg = DirectUtils.getDirectGraphics(g);

        dg.drawPixels(
            rgb,
            processAlpha,
            0,
            width,
            0,
            0,
            width,
            height,
            0,
            DirectGraphics.TYPE_INT_8888_ARGB
        );

        return out;
    }

    /**
     * Replacement for Image.getRGB(...).
     *
     * Nokia DirectGraphics reads pixels from a graphics context, so an
     * arbitrary source Image is first drawn onto a transparent mutable image.
     */
    static void getRGB(Image source,
                       int[] rgbData,
                       int offset,
                       int scanlength,
                       int x,
                       int y,
                       int width,
                       int height) {
        int sw = source.getWidth();
        int sh = source.getHeight();

        Image temp = DirectUtils.createImage(sw, sh, 0x00000000);
        Graphics tg = temp.getGraphics();
        tg.drawImage(source, 0, 0, Graphics.LEFT | Graphics.TOP);

        DirectGraphics dg = DirectUtils.getDirectGraphics(tg);
        dg.getPixels(
            rgbData,
            offset,
            scanlength,
            x,
            y,
            width,
            height,
            DirectGraphics.TYPE_INT_8888_ARGB
        );
    }
}
