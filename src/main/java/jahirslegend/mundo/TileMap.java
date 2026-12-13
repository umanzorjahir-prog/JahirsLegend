package jahirslegend.mundo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import jahirslegend.motor.Camara;
import jahirslegend.motor.Config;
import jahirslegend.recursos.SueloProcedural;

/**
 * Escenario construido con la técnica Tile Map: una matriz de dos dimensiones
 * donde cada casilla guarda el índice del tile (imagen) que se pinta en el canvas.
 * La fila 0 es la parte más alta del mapa; el jugador empieza en la última fila.
 */
public class TileMap {

    private final int filas;
    private final int[][] mapa;
    private final boolean[][] camino;
    private final int[] centroCamino;
    private final List<Image> paleta = new ArrayList<>();
    private final int filasArena;

    private TileMap(int filas, int filasArena) {
        this.filas = filas;
        this.filasArena = filasArena;
        this.mapa = new int[filas][Config.COLUMNAS];
        this.camino = new boolean[filas][Config.COLUMNAS];
        this.centroCamino = new int[filas];
    }

    /**
     * Genera el mapa de un nivel: pasto con un sendero de tierra que serpentea
     * hacia arriba. El sendero usa "autotile": según qué vecinos también son
     * sendero se escoge el tile con el borde de pasto correcto.
     */
    public static TileMap generar(Nivel nivel) {
        int filasArena = nivel.esNivelJefe() ? Config.FILAS_PANTALLA : 0;
        TileMap t = new TileMap(nivel.getLongitud(), filasArena);
        Random azar = new Random(nivel.getSemilla());

        SueloProcedural.Paleta paleta = SueloProcedural.paraNivel(nivel.getNumero());
        List<Image> pasto = SueloProcedural.pasto(paleta, nivel.getSemilla());
        List<Image> sendero = SueloProcedural.sendero(paleta, nivel.getSemilla());
        List<Image> arena = SueloProcedural.adoquin(paleta, nivel.getSemilla());
        int iPasto = 0;
        t.paleta.addAll(pasto);
        int iSendero = t.paleta.size();
        t.paleta.addAll(sendero);
        int iArena = t.paleta.size();
        t.paleta.addAll(arena);

        // 1) trazar el sendero (3 tiles de ancho, se desplaza de a 1 columna)
        int centro = Config.COLUMNAS / 2;
        for (int f = t.filas - 1; f >= 0; f--) {
            boolean enArena = f < filasArena;
            boolean plazaFinal = !nivel.esNivelJefe() && f < 4;
            if (f % 4 == 0 && !enArena && f < t.filas - 6) {
                if (f < 14) {
                    centro += Integer.compare(Config.COLUMNAS / 2, centro); // se alinea con la salida
                } else {
                    int paso = azar.nextInt(3) - 1;
                    if (centro <= 4) paso = 1;
                    if (centro >= Config.COLUMNAS - 5) paso = -1;
                    centro += paso;
                }
                centro = Math.max(3, Math.min(Config.COLUMNAS - 4, centro));
            }
            t.centroCamino[f] = centro;
            int ancho = plazaFinal ? 3 : 1;
            for (int c = 0; c < Config.COLUMNAS; c++) {
                t.camino[f][c] = enArena || Math.abs(c - centro) <= ancho;
            }
        }
        // 2) escoger el tile de cada casilla
        for (int f = 0; f < t.filas; f++) {
            for (int c = 0; c < Config.COLUMNAS; c++) {
                if (f < filasArena) {
                    t.mapa[f][c] = iArena + variante(azar, arena.size());
                } else if (t.camino[f][c]) {
                    int mascara = (t.vecinoCamino(f - 1, c) ? 1 : 0) | (t.vecinoCamino(f, c + 1) ? 2 : 0)
                            | (t.vecinoCamino(f + 1, c) ? 4 : 0) | (t.vecinoCamino(f, c - 1) ? 8 : 0);
                    t.mapa[f][c] = iSendero + mascara * SueloProcedural.VARIANTES_SENDERO
                            + azar.nextInt(SueloProcedural.VARIANTES_SENDERO);
                } else {
                    t.mapa[f][c] = iPasto + variante(azar, pasto.size());
                }
            }
        }
        return t;
    }

    /** Fuera del mapa por arriba/abajo cuenta como sendero (no dibuja borde). */
    private boolean vecinoCamino(int f, int c) {
        if (c < 0 || c >= Config.COLUMNAS) {
            return false;
        }
        if (f < 0 || f >= filas) {
            return true;
        }
        return camino[f][c];
    }

    /** El primer tile de cada lista sale más seguido para que el suelo no se vea como tablero. */
    private static int variante(Random azar, int cantidad) {
        if (cantidad <= 1 || azar.nextDouble() < 0.7) {
            return 0;
        }
        return 1 + azar.nextInt(cantidad - 1);
    }

    /** Solo se pintan las filas visibles en la cámara. */
    public void dibujar(GraphicsContext gc, Camara camara) {
        int t = Config.TILE;
        int inicio = Math.max(0, (int) Math.floor(camara.getY() / t) - 1);
        int fin = Math.min(filas - 1, (int) Math.ceil(camara.getAbajo() / t) + 1);
        for (int f = inicio; f <= fin; f++) {
            double py = Math.round(camara.aPantallaY(f * t));
            for (int c = 0; c < Config.COLUMNAS; c++) {
                Image img = paleta.get(mapa[f][c]);
                gc.drawImage(img, Math.round(camara.aPantallaX(c * t)), py, t, t);
            }
        }
    }

    public boolean esCamino(int fila, int columna) {
        if (fila < 0 || fila >= filas || columna < 0 || columna >= Config.COLUMNAS) {
            return false;
        }
        return camino[fila][columna];
    }

    public int getCentroCamino(int fila) {
        return centroCamino[Math.max(0, Math.min(filas - 1, fila))];
    }

    public int filaDeY(double y) {
        return (int) Math.floor(y / Config.TILE);
    }

    public int getFilas() {
        return filas;
    }

    public int getFilasArena() {
        return filasArena;
    }

    public double getAltoMundo() {
        return filas * (double) Config.TILE;
    }

    public int[][] getMatriz() {
        return mapa;
    }
}
