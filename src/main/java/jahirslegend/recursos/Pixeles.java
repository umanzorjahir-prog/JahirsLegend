package jahirslegend.recursos;

import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;

/** Utilidades para leer y escribir pixeles ARGB de una imagen. */
final class Pixeles {

    private Pixeles() {
    }

    static int[] leer(Image img) {
        int w = (int) img.getWidth();
        int h = (int) img.getHeight();
        int[] buf = new int[w * h];
        img.getPixelReader().getPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), buf, 0, w);
        return buf;
    }

    static WritableImage crear(int[] buf, int w, int h) {
        WritableImage img = new WritableImage(w, h);
        img.getPixelWriter().setPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), buf, 0, w);
        return img;
    }

    static boolean opaco(int argb) {
        return (argb >>> 24) > 20;
    }

    /** Devuelve {minX, minY, maxX, maxY} de los pixeles visibles de una región o null si está vacía. */
    static int[] limitesOpacos(int[] px, int anchoImg, int x0, int y0, int w, int h) {
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = -1, maxY = -1;
        for (int y = y0; y < y0 + h; y++) {
            int fila = y * anchoImg;
            for (int x = x0; x < x0 + w; x++) {
                if (opaco(px[fila + x])) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }
        if (maxX < 0) {
            return null;
        }
        return new int[]{minX - x0, minY - y0, maxX - x0, maxY - y0};
    }
}
