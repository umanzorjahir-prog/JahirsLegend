package jahirslegend.recursos;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import jahirslegend.motor.Config;

/**
 * Genera por código los tiles del suelo en pixel art (16x16, escalados x3):
 * pasto, sendero de tierra con bordes redondeados (autotile según los vecinos)
 * y adoquines para la arena del jefe. Cada nivel tiene su propia paleta.
 */
public final class SueloProcedural {

    /** Colores del suelo de un nivel. */
    public static final class Paleta {
        final int pasto, pastoOscuro, pastoClaro, flor1, flor2;
        final int tierra, tierraOscura, tierraClara, piedra;

        Paleta(String... c) {
            pasto = rgb(c[0]); pastoOscuro = rgb(c[1]); pastoClaro = rgb(c[2]);
            flor1 = rgb(c[3]); flor2 = rgb(c[4]);
            tierra = rgb(c[5]); tierraOscura = rgb(c[6]); tierraClara = rgb(c[7]); piedra = rgb(c[8]);
        }
    }

    private static final int T = Config.TAM_TILE_ORIGEN;
    /** Variantes de ruido por cada forma de sendero (evita que se note la repetición). */
    public static final int VARIANTES_SENDERO = 3;

    private SueloProcedural() {
    }

    public static Paleta paraNivel(int nivel) {
        switch (nivel) {
            case 2:
                return new Paleta("#8da83c", "#6a8329", "#b3c75a", "#f6e27a", "#e9a13b",
                        "#c79b60", "#976b3c", "#e0b97f", "#b0a48f");
            case 3:
                return new Paleta("#4e7f3d", "#355d2a", "#6a9d4f", "#d9534f", "#f0e6d0",
                        "#9c7458", "#6f4d37", "#b88f6f", "#8f8580");
            case 4:
                return new Paleta("#3b5c3f", "#273f2b", "#557a55", "#b98be0", "#7fd1c7",
                        "#6f5d50", "#4c3e35", "#8a7768", "#7a7380");
            default:
                return new Paleta("#5aa03c", "#3e7d2c", "#7cc152", "#f4f0d0", "#f2c94c",
                        "#b98d58", "#8a6237", "#d3aa73", "#a59a8c");
        }
    }

    /** 4 variantes de pasto (la 0 es la más lisa y la que más se usa). */
    public static List<Image> pasto(Paleta p, long semilla) {
        List<Image> lista = new ArrayList<>();
        for (int v = 0; v < 4; v++) {
            int[] px = new int[T * T];
            long s = semilla * 101 + v;
            for (int y = 0; y < T; y++) {
                for (int x = 0; x < T; x++) {
                    px[y * T + x] = pixelPasto(p, s, x, y);
                }
            }
            int matas = 2 + v;
            for (int k = 0; k < matas; k++) {
                int tx = 1 + (int) (ruido(s, k, 77) * (T - 2));
                int ty = 1 + (int) (ruido(s, k, 91) * (T - 3));
                poner(px, tx, ty, p.pastoClaro);
                poner(px, tx - 1, ty + 1, p.pastoClaro);
                poner(px, tx + 1, ty + 1, p.pastoClaro);
                poner(px, tx, ty + 1, p.pastoOscuro);
            }
            if (v == 3) {
                for (int k = 0; k < 2; k++) {
                    int fx = 2 + (int) (ruido(s, k, 13) * (T - 4));
                    int fy = 2 + (int) (ruido(s, k, 17) * (T - 4));
                    poner(px, fx, fy, k == 0 ? p.flor1 : p.flor2);
                    poner(px, fx, fy + 1, p.pastoOscuro);
                }
            }
            lista.add(GestorImagenes.escalar(Pixeles.crear(px, T, T), Config.ESCALA));
        }
        return lista;
    }

    /**
     * Sendero de tierra. Índice = mascara * VARIANTES_SENDERO + variante, donde
     * la máscara indica qué vecinos también son sendero: N=1, E=2, S=4, O=8.
     * Donde el vecino es pasto se dibuja un borde de pasto irregular.
     */
    public static List<Image> sendero(Paleta p, long semilla) {
        List<Image> lista = new ArrayList<>();
        for (int mascara = 0; mascara < 16; mascara++) {
            for (int v = 0; v < VARIANTES_SENDERO; v++) {
                lista.add(GestorImagenes.escalar(Pixeles.crear(tileSendero(p, semilla * 7 + v, mascara), T, T), Config.ESCALA));
            }
        }
        return lista;
    }

    private static int[] tileSendero(Paleta p, long s, int m) {
        boolean n = (m & 1) != 0, e = (m & 2) != 0, sur = (m & 4) != 0, o = (m & 8) != 0;
        int[] px = new int[T * T];
        double r = 5;
        for (int y = 0; y < T; y++) {
            for (int x = 0; x < T; x++) {
                double d = 99;
                if (!n) d = Math.min(d, y);
                if (!sur) d = Math.min(d, T - 1 - y);
                if (!o) d = Math.min(d, x);
                if (!e) d = Math.min(d, T - 1 - x);
                // esquinas exteriores redondeadas
                if (!n && !o && x < r && y < r) d = Math.min(d, r - Math.hypot(r - x - 0.5, r - y - 0.5));
                if (!n && !e && x > T - 1 - r && y < r) d = Math.min(d, r - Math.hypot(r - (T - 1 - x) - 0.5, r - y - 0.5));
                if (!sur && !o && x < r && y > T - 1 - r) d = Math.min(d, r - Math.hypot(r - x - 0.5, r - (T - 1 - y) - 0.5));
                if (!sur && !e && x > T - 1 - r && y > T - 1 - r) d = Math.min(d, r - Math.hypot(r - (T - 1 - x) - 0.5, r - (T - 1 - y) - 0.5));
                double umbral = 1.6 + ruido(s, x * 3 + 1, y * 5 + 2) * 1.2;
                int c;
                if (d < umbral - 1) {
                    c = pixelPasto(p, s, x, y);
                } else if (d < umbral) {
                    c = p.pastoOscuro;
                } else if (d < umbral + 1) {
                    c = p.tierraOscura;
                } else {
                    double q = ruido(s, x, y);
                    c = q < 0.04 ? p.tierraOscura : (q < 0.09 ? p.tierraClara : p.tierra);
                }
                px[y * T + x] = c;
            }
        }
        // piedritas sueltas en la tierra
        for (int k = 0; k < 2; k++) {
            int qx = 4 + (int) (ruido(s, k, 31) * (T - 8));
            int qy = 4 + (int) (ruido(s, k, 37) * (T - 8));
            if (px[qy * T + qx] == p.tierra || px[qy * T + qx] == p.tierraClara) {
                poner(px, qx, qy, p.piedra);
                poner(px, qx + 1, qy, p.piedra);
                poner(px, qx, qy + 1, p.tierraOscura);
                poner(px, qx + 1, qy + 1, p.tierraOscura);
            }
        }
        return px;
    }

    /** Adoquines para la arena del jefe (se repiten sin costuras). */
    public static List<Image> adoquin(Paleta p, long semilla) {
        List<Image> lista = new ArrayList<>();
        int mortero = mezclar(p.piedra, 0xFF000000, 0.55);
        for (int v = 0; v < 4; v++) {
            long s = semilla * 13 + v;
            int[] px = new int[T * T];
            for (int y = 0; y < T; y++) {
                int fila = y / 8;
                int yEnFila = y % 8;
                int desfase = fila == 0 ? 0 : 3;
                for (int x = 0; x < T; x++) {
                    int xx = (x + desfase) % T;
                    int celda = xx < 6 ? 0 : (xx < 11 ? 1 : 2);
                    boolean junta = yEnFila == 0 || xx == 0 || xx == 6 || xx == 11;
                    if (junta) {
                        px[y * T + x] = mortero;
                        continue;
                    }
                    double tono = 0.85 + ruido(s, celda + fila * 3, 5) * 0.3;
                    int c = mezclar(p.piedra, 0xFF000000, 1 - tono);
                    if (yEnFila == 1) c = mezclar(c, 0xFFFFFFFF, 0.18);
                    if (yEnFila == 7) c = mezclar(c, 0xFF000000, 0.22);
                    if (ruido(s, x, y) < 0.05) c = mezclar(c, 0xFF000000, 0.15);
                    px[y * T + x] = c;
                }
            }
            lista.add(GestorImagenes.escalar(Pixeles.crear(px, T, T), Config.ESCALA));
        }
        return lista;
    }

    // ------------------------------------------------------------------ utilidades

    private static int pixelPasto(Paleta p, long s, int x, int y) {
        double q = ruido(s, x, y);
        return q < 0.09 ? p.pastoOscuro : (q < 0.14 ? p.pastoClaro : p.pasto);
    }

    private static void poner(int[] px, int x, int y, int c) {
        if (x >= 0 && y >= 0 && x < T && y < T) {
            px[y * T + x] = c;
        }
    }

    /** Ruido determinista en [0, 1). */
    private static double ruido(long s, int x, int y) {
        long h = s * 0x9E3779B97F4A7C15L + x * 0xC2B2AE3D27D4EB4FL + y * 0x165667B19E3779F9L;
        h ^= h >>> 29;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 32;
        return (h >>> 11) * 0x1.0p-53;
    }

    private static int rgb(String hex) {
        Color c = Color.web(hex);
        return 0xFF000000 | ((int) Math.round(c.getRed() * 255) << 16)
                | ((int) Math.round(c.getGreen() * 255) << 8) | (int) Math.round(c.getBlue() * 255);
    }

    private static int mezclar(int a, int b, double t) {
        int r = (int) (((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = (int) (((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = (int) ((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }
}
