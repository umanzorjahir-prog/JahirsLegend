package jahirslegend.recursos;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import jahirslegend.motor.Config;

/**
 * Hoja de sprites horizontal (todos los frames en una fila, como exporta Aseprite).
 * La cantidad de frames se detecta sola buscando las columnas transparentes que
 * separan cada frame; se puede forzar en config/sprites.properties.
 */
public class HojaSprites {

    private final String ruta;
    private final Image imagen;
    private final int frames;
    private final int anchoFrame;
    private final int altoFrame;
    private final int escala;
    /** Centro horizontal del cuerpo visible dentro del frame (px escalados). */
    private final double pivoteX;
    /** Fila más baja con pixeles visibles: donde están los "pies" (px escalados). */
    private final double pie;
    private final double anchoVisible;
    private final double altoVisible;

    /** Resultado del análisis de la imagen original, antes de escalar. */
    private static final class Analisis {
        Image original;
        String ruta;
        int frames;
        int anchoFrame;
        int alto;
        int[] limites0;
        int pie;
    }

    private HojaSprites(Analisis a, int escala) {
        this.ruta = a.ruta;
        this.escala = escala;
        this.imagen = GestorImagenes.escalar(a.original, escala);
        this.frames = a.frames;
        this.anchoFrame = a.anchoFrame * escala;
        this.altoFrame = a.alto * escala;
        this.pivoteX = (a.limites0[0] + a.limites0[2] + 1) / 2.0 * escala;
        this.pie = a.pie * escala;
        this.anchoVisible = (a.limites0[2] - a.limites0[0] + 1) * escala;
        this.altoVisible = (a.limites0[3] - a.limites0[1] + 1) * escala;
    }

    /** Carga con una escala fija. */
    public static HojaSprites cargar(String ruta, int escala, int framesForzados) {
        HojaSprites h = new HojaSprites(analizar(ruta, framesForzados), escala);
        h.reportar();
        return h;
    }

    /** Carga eligiendo la escala más grande (máximo Config.ESCALA) cuyo alto visible no pase del máximo. */
    public static HojaSprites cargarConAlturaMaxima(String ruta, double alturaMaxima) {
        Analisis a = analizar(ruta, 0);
        int esc = Config.ESCALA;
        int alto = a.limites0[3] - a.limites0[1] + 1;
        while (esc > 1 && alto * esc > alturaMaxima) {
            esc--;
        }
        HojaSprites h = new HojaSprites(a, esc);
        h.reportar();
        return h;
    }

    private static Analisis analizar(String ruta, int framesForzados) {
        Analisis a = new Analisis();
        a.ruta = ruta;
        a.original = GestorImagenes.cargarArchivo(ruta);
        if (a.original == null) {
            a.original = GestorImagenes.marcador(32, 32);
        }
        int w = (int) a.original.getWidth();
        int h = (int) a.original.getHeight();
        int[] px = Pixeles.leer(a.original);

        int n = framesForzados > 0 ? framesForzados : ConfigSprites.frames(ruta);
        if (n <= 0) {
            n = detectarFrames(px, w, h);
        }
        a.frames = Math.max(1, n);
        a.anchoFrame = Math.max(1, w / a.frames);
        a.alto = h;

        a.limites0 = Pixeles.limitesOpacos(px, w, 0, 0, a.anchoFrame, h);
        if (a.limites0 == null) {
            a.limites0 = new int[]{0, 0, a.anchoFrame - 1, h - 1};
        }
        int pie = 0;
        for (int k = 0; k < a.frames; k++) {
            int[] b = Pixeles.limitesOpacos(px, w, k * a.anchoFrame, 0, a.anchoFrame, h);
            if (b != null) {
                pie = Math.max(pie, b[3] + 1);
            }
        }
        a.pie = pie > 0 ? pie : h;
        return a;
    }

    /**
     * Detecta cuántos frames tiene una tira horizontal. Se prueba cada divisor
     * del ancho: es válido si casi todas las fronteras entre frames son columnas
     * transparentes y ningún frame intermedio está vacío. Se escoge el mayor.
     */
    static int detectarFrames(int[] px, int w, int h) {
        boolean[] vacia = new boolean[w];
        for (int x = 0; x < w; x++) {
            boolean v = true;
            for (int y = 0; y < h && v; y++) {
                if (Pixeles.opaco(px[y * w + x])) {
                    v = false;
                }
            }
            vacia[x] = v;
        }
        int mejor = 0;
        for (int n = 2; n <= 64; n++) {
            if (w % n != 0) {
                continue;
            }
            int fw = w / n;
            if (fw < 8 || fw < h / 4) {
                break;
            }
            int limpias = 0;
            for (int k = 1; k < n; k++) {
                int b = k * fw;
                if (vacia[b] || vacia[b - 1]) {
                    limpias++;
                }
            }
            if (limpias < Math.ceil((n - 1) * 0.8)) {
                continue;
            }
            // frames vacíos solo se permiten al final de la tira
            int ultimoConContenido = -1;
            boolean huecoIntermedio = false;
            boolean vistoVacio = false;
            for (int k = 0; k < n; k++) {
                boolean tiene = false;
                for (int x = k * fw; x < (k + 1) * fw && !tiene; x++) {
                    tiene = !vacia[x];
                }
                if (tiene) {
                    if (vistoVacio) {
                        huecoIntermedio = true;
                    }
                    ultimoConContenido = k;
                } else {
                    vistoVacio = true;
                }
            }
            if (huecoIntermedio || ultimoConContenido < 0 || ultimoConContenido + 1 < (n + 1) / 2) {
                continue;
            }
            mejor = n;
        }
        if (mejor == 0) {
            mejor = (h > 0 && w >= 2 * h && w % h == 0) ? w / h : 1;
        }
        return mejor;
    }

    private void reportar() {
        System.out.printf("[Sprites] %-55s %2d frames de %dx%d (escala x%d)%n",
                ruta, frames, anchoFrame / escala, altoFrame / escala, escala);
    }

    /**
     * Dibuja un frame alineando el centro del cuerpo con pivoteXPantalla y los
     * pies con pieYPantalla. Si volteado es true se refleja horizontalmente.
     */
    public void dibujarFrame(GraphicsContext gc, int frame, double pivoteXPantalla, double pieYPantalla, boolean volteado) {
        int f = Math.max(0, Math.min(frames - 1, frame));
        double sx = f * anchoFrame;
        double py = Math.round(pieYPantalla - pie);
        if (volteado) {
            double px = Math.round(pivoteXPantalla - (anchoFrame - pivoteX));
            gc.save();
            gc.translate(px + anchoFrame, py);
            gc.scale(-1, 1);
            gc.drawImage(imagen, sx, 0, anchoFrame, altoFrame, 0, 0, anchoFrame, altoFrame);
            gc.restore();
        } else {
            double px = Math.round(pivoteXPantalla - pivoteX);
            gc.drawImage(imagen, sx, 0, anchoFrame, altoFrame, px, py, anchoFrame, altoFrame);
        }
    }

    public Image getImagen() {
        return imagen;
    }

    public int getFrames() {
        return frames;
    }

    public int getAnchoFrame() {
        return anchoFrame;
    }

    public int getAltoFrame() {
        return altoFrame;
    }

    public int getEscala() {
        return escala;
    }

    public double getAnchoVisible() {
        return anchoVisible;
    }

    public double getAltoVisible() {
        return altoVisible;
    }

    public String getRuta() {
        return ruta;
    }
}
