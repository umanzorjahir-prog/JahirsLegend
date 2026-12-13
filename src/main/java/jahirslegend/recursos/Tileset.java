package jahirslegend.recursos;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * Analiza una hoja de tiles (Tiles.png, Interior-01.png) y separa los tiles de
 * relleno completamente opacos por color: pasto (verde), tierra (café) y piedra (gris).
 * Si una categoría no existe en la imagen se generan tiles por código.
 */
public class Tileset {

    private final List<Image> pasto = new ArrayList<>();
    private final List<Image> tierra = new ArrayList<>();
    private final List<Image> piedra = new ArrayList<>();
    /** Categoría con más tiles (para hojas de interior). */
    private final List<Image> dominante = new ArrayList<>();

    private static final class Candidato {
        int cx, cy;
        double r, g, b, desviacion;
    }

    public static Tileset analizar(Image img, int tam, int escala) {
        Tileset t = new Tileset();
        if (img == null) {
            return t;
        }
        int w = (int) img.getWidth();
        int h = (int) img.getHeight();
        int[] px = Pixeles.leer(img);
        List<Candidato> verdes = new ArrayList<>();
        List<Candidato> cafes = new ArrayList<>();
        List<Candidato> grises = new ArrayList<>();
        List<Candidato> otros = new ArrayList<>();
        Set<Integer> vistos = new HashSet<>();
        int[] celda = new int[tam * tam];

        for (int cy = 0; cy + tam <= h; cy += tam) {
            for (int cx = 0; cx + tam <= w; cx += tam) {
                boolean completo = true;
                double r = 0, g = 0, b = 0;
                for (int y = 0; y < tam && completo; y++) {
                    for (int x = 0; x < tam; x++) {
                        int p = px[(cy + y) * w + cx + x];
                        if ((p >>> 24) < 250) {
                            completo = false;
                            break;
                        }
                        celda[y * tam + x] = p;
                        r += (p >> 16) & 0xFF;
                        g += (p >> 8) & 0xFF;
                        b += p & 0xFF;
                    }
                }
                if (!completo || !vistos.add(Arrays.hashCode(celda))) {
                    continue;
                }
                int n = tam * tam;
                Candidato c = new Candidato();
                c.cx = cx;
                c.cy = cy;
                c.r = r / n;
                c.g = g / n;
                c.b = b / n;
                double lum = (c.r + c.g + c.b) / 3;
                double dev = 0;
                for (int p : celda) {
                    dev += Math.abs(((p >> 16 & 0xFF) + (p >> 8 & 0xFF) + (p & 0xFF)) / 3.0 - lum);
                }
                c.desviacion = dev / n;
                double max = Math.max(c.r, Math.max(c.g, c.b));
                double min = Math.min(c.r, Math.min(c.g, c.b));
                if (c.g > c.r + 8 && c.g > c.b + 8) {
                    verdes.add(c);
                } else if (c.r > c.b + 20 && c.r >= c.g - 5) {
                    cafes.add(c);
                } else if (max - min < 28) {
                    grises.add(c);
                } else {
                    otros.add(c);
                }
            }
        }
        t.pasto.addAll(elegir(img, verdes, tam, escala));
        t.tierra.addAll(elegir(img, cafes, tam, escala));
        t.piedra.addAll(elegir(img, grises, tam, escala));

        List<Candidato> mayor = verdes;
        for (List<Candidato> l : List.of(cafes, grises, otros)) {
            if (l.size() > mayor.size()) {
                mayor = l;
            }
        }
        t.dominante.addAll(elegir(img, mayor, tam, escala));
        System.out.printf("[Tiles] pasto=%d tierra=%d piedra=%d (de %d tiles de relleno)%n",
                t.pasto.size(), t.tierra.size(), t.piedra.size(),
                verdes.size() + cafes.size() + grises.size() + otros.size());
        return t;
    }

    /** Escoge hasta 4 tiles de color parecido, el más liso primero. */
    private static List<Image> elegir(Image img, List<Candidato> lista, int tam, int escala) {
        List<Image> res = new ArrayList<>();
        if (lista.isEmpty()) {
            return res;
        }
        double[] rs = lista.stream().mapToDouble(c -> c.r).sorted().toArray();
        double[] gs = lista.stream().mapToDouble(c -> c.g).sorted().toArray();
        double[] bs = lista.stream().mapToDouble(c -> c.b).sorted().toArray();
        double mr = rs[rs.length / 2], mg = gs[gs.length / 2], mb = bs[bs.length / 2];
        List<Candidato> cerca = new ArrayList<>();
        for (Candidato c : lista) {
            double d = Math.abs(c.r - mr) + Math.abs(c.g - mg) + Math.abs(c.b - mb);
            if (d < 45) {
                cerca.add(c);
            }
        }
        if (cerca.isEmpty()) {
            cerca.addAll(lista);
        }
        cerca.sort((a, b) -> Double.compare(a.desviacion, b.desviacion));
        for (int i = 0; i < cerca.size() && i < 4; i++) {
            Candidato c = cerca.get(i);
            res.add(GestorImagenes.escalar(GestorImagenes.recortar(img, c.cx, c.cy, tam, tam), escala));
        }
        return res;
    }

    /** Tile de pixel art generado por código (respaldo si el tileset no trae esa categoría). */
    public static List<Image> generar(Color base, long semilla, int tam, int escala, int variantes) {
        List<Image> lista = new ArrayList<>();
        for (int v = 0; v < variantes; v++) {
            Random r = new Random(semilla * 31 + v);
            int[] buf = new int[tam * tam];
            for (int i = 0; i < buf.length; i++) {
                double ruido = (r.nextDouble() - 0.5) * 0.10;
                Color c = base.deriveColor(0, 1, 1 + ruido, 1);
                if (r.nextDouble() < (v == 0 ? 0.04 : 0.10)) {
                    c = base.darker();
                } else if (r.nextDouble() < 0.04) {
                    c = base.brighter();
                }
                buf[i] = argb(c);
            }
            lista.add(GestorImagenes.escalar(Pixeles.crear(buf, tam, tam), escala));
        }
        return lista;
    }

    private static int argb(Color c) {
        return 0xFF000000 | ((int) (c.getRed() * 255) << 16) | ((int) (c.getGreen() * 255) << 8) | (int) (c.getBlue() * 255);
    }

    public List<Image> getPasto() {
        return pasto;
    }

    public List<Image> getTierra() {
        return tierra;
    }

    public List<Image> getPiedra() {
        return piedra;
    }

    public List<Image> getDominante() {
        return dominante;
    }
}
