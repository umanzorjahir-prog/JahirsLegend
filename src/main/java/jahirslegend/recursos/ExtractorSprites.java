package jahirslegend.recursos;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.image.Image;

/**
 * Encuentra los objetos sueltos dentro de una imagen (por ejemplo cada roca de
 * Props-Rocks.png) buscando grupos de pixeles visibles conectados.
 */
public final class ExtractorSprites {

    /** Región encontrada dentro de la imagen. */
    public static final class Region {
        public final int x, y, ancho, alto, pixeles;

        Region(int x, int y, int ancho, int alto, int pixeles) {
            this.x = x;
            this.y = y;
            this.ancho = ancho;
            this.alto = alto;
            this.pixeles = pixeles;
        }
    }

    private ExtractorSprites() {
    }

    /**
     * @param radioUnion pixeles separados por menos de esta distancia se consideran el mismo objeto
     * @param pixelesMinimos regiones más pequeñas se descartan
     * @return regiones ordenadas de mayor a menor
     */
    public static List<Region> buscar(Image img, int radioUnion, int pixelesMinimos) {
        List<Region> regiones = new ArrayList<>();
        if (img == null) {
            return regiones;
        }
        int w = (int) img.getWidth();
        int h = (int) img.getHeight();
        int[] px = Pixeles.leer(img);
        boolean[] visto = new boolean[w * h];
        int[] cola = new int[w * h];
        for (int inicio = 0; inicio < px.length; inicio++) {
            if (visto[inicio] || !Pixeles.opaco(px[inicio])) {
                continue;
            }
            int cabeza = 0, fin = 0;
            cola[fin++] = inicio;
            visto[inicio] = true;
            int minX = w, minY = h, maxX = 0, maxY = 0, cuenta = 0;
            while (cabeza < fin) {
                int p = cola[cabeza++];
                int px0 = p % w, py0 = p / w;
                cuenta++;
                if (px0 < minX) minX = px0;
                if (px0 > maxX) maxX = px0;
                if (py0 < minY) minY = py0;
                if (py0 > maxY) maxY = py0;
                for (int dy = -radioUnion; dy <= radioUnion; dy++) {
                    int ny = py0 + dy;
                    if (ny < 0 || ny >= h) continue;
                    for (int dx = -radioUnion; dx <= radioUnion; dx++) {
                        int nx = px0 + dx;
                        if (nx < 0 || nx >= w) continue;
                        int q = ny * w + nx;
                        if (!visto[q] && Pixeles.opaco(px[q])) {
                            visto[q] = true;
                            cola[fin++] = q;
                        }
                    }
                }
            }
            if (cuenta >= pixelesMinimos) {
                regiones.add(new Region(minX, minY, maxX - minX + 1, maxY - minY + 1, cuenta));
            }
        }
        regiones.sort((a, b) -> Integer.compare(b.pixeles, a.pixeles));
        return regiones;
    }

    public static Image recortar(Image img, Region r) {
        return GestorImagenes.recortar(img, r.x, r.y, r.ancho, r.alto);
    }
}
