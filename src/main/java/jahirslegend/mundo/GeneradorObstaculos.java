package jahirslegend.mundo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import jahirslegend.entidades.Arbol;
import jahirslegend.entidades.Colmena;
import jahirslegend.entidades.Decoracion;
import jahirslegend.entidades.Edificio;
import jahirslegend.entidades.Obstaculo;
import jahirslegend.entidades.Roca;
import jahirslegend.motor.Camara;
import jahirslegend.motor.Config;
import jahirslegend.recursos.Recursos;

/**
 * Cada cierta distancia recorrida genera nuevos obstáculos en posiciones
 * aleatorias, justo arriba de la pantalla. Nunca los coloca sobre el sendero,
 * así siempre existe una ruta para avanzar.
 */
public class GeneradorObstaculos {

    private static final int FILAS_ENTRE_FRANJAS = 3;

    private final Nivel nivel;
    private final TileMap mapa;
    private final Random azar;
    private final double yMinimo;
    private double siguienteY;

    public GeneradorObstaculos(Nivel nivel, TileMap mapa) {
        this.nivel = nivel;
        this.mapa = mapa;
        this.azar = new Random(nivel.getSemilla() * 7919 + 17);
        int filasLibres = mapa.getFilasArena() > 0 ? mapa.getFilasArena() : 5;
        this.yMinimo = filasLibres * (double) Config.TILE;
    }

    public void iniciar(double yInicial) {
        siguienteY = yInicial;
    }

    /** Genera franjas nuevas mientras el borde superior de la cámara avanza. */
    public void actualizar(Mundo mundo, Camara camara) {
        double frontera = camara.getY() - Config.TILE;
        while (siguienteY > frontera && siguienteY > yMinimo) {
            generarFranja(mundo, siguienteY);
            siguienteY -= FILAS_ENTRE_FRANJAS * Config.TILE;
        }
    }

    private void generarFranja(Mundo mundo, double yBase) {
        double d = nivel.getDensidad();
        int cantidad = (int) d + (azar.nextDouble() < d - (int) d ? 1 : 0);
        for (int i = 0; i < cantidad; i++) {
            for (int intento = 0; intento < 10; intento++) {
                double cx = 20 + azar.nextDouble() * (Config.ANCHO - 40);
                double base = yBase - azar.nextDouble() * FILAS_ENTRE_FRANJAS * Config.TILE;
                Obstaculo o = crearAleatorio(cx, base);
                if (o != null && o.getLimitesImagen().getMinY() >= yMinimo - (mapa.getFilasArena() > 0 ? 0 : Config.TILE * 2)
                        && esValido(o.getLimites(), mundo, 22)) {
                    mundo.agregar(o);
                    break;
                }
            }
        }
        List<Image> deco = Recursos.grupo("decoracion");
        if (!deco.isEmpty() && azar.nextDouble() < 0.75) {
            for (int intento = 0; intento < 6; intento++) {
                Image img = deco.get(azar.nextInt(deco.size()));
                double cx = 20 + azar.nextDouble() * (Config.ANCHO - 40);
                double base = yBase - azar.nextDouble() * FILAS_ENTRE_FRANJAS * Config.TILE;
                Decoracion dec = new Decoracion(img, cx, base);
                if (esValido(dec.getLimites(), mundo, 0)) {
                    mundo.agregar(dec);
                    break;
                }
            }
        }
    }

    /** Elige un tipo de obstáculo según lo que el nivel permite. */
    private Obstaculo crearAleatorio(double cx, double base) {
        List<String> tipos = new ArrayList<>();
        List<Image> arboles = new ArrayList<>();
        for (String color : nivel.getArboles()) {
            arboles.addAll(Recursos.grupo("arboles." + color));
        }
        for (int i = 0; i < 6 && !arboles.isEmpty(); i++) tipos.add("arbol");
        for (int i = 0; i < 3 && nivel.tieneRocas() && !Recursos.grupo("rocas").isEmpty(); i++) tipos.add("roca");
        if (nivel.tieneEdificios() && !Recursos.grupo("edificios").isEmpty()) tipos.add("edificio");
        if (nivel.tieneColmenas() && !Recursos.grupo("colmena").isEmpty()) tipos.add("colmena");
        if (tipos.isEmpty()) {
            return null;
        }
        switch (tipos.get(azar.nextInt(tipos.size()))) {
            case "arbol":
                return new Arbol(arboles.get(azar.nextInt(arboles.size())), cx, base);
            case "roca":
                return new Roca(elegir(Recursos.grupo("rocas")), cx, base);
            case "edificio":
                return new Edificio(elegir(Recursos.grupo("edificios")), cx, base);
            default:
                return new Colmena(elegir(Recursos.grupo("colmena")), cx, base);
        }
    }

    private Image elegir(List<Image> lista) {
        return lista.get(azar.nextInt(lista.size()));
    }

    /** No puede salir del escenario, tocar el sendero ni encimarse con otro obstáculo. */
    private boolean esValido(Rectangle2D r, Mundo mundo, double separacion) {
        if (r.getMinX() < 0 || r.getMaxX() > Config.ANCHO || r.getMinY() < yMinimo - Config.TILE) {
            return false;
        }
        int t = Config.TILE;
        int f0 = mapa.filaDeY(r.getMinY()) - 1;
        int f1 = mapa.filaDeY(r.getMaxY() - 1) + 1;
        int c0 = (int) (r.getMinX() / t);
        int c1 = (int) ((r.getMaxX() - 1) / t);
        for (int f = f0; f <= f1; f++) {
            for (int c = c0; c <= c1; c++) {
                if (mapa.esCamino(f, c)) {
                    return false;
                }
            }
        }
        Rectangle2D ampliado = new Rectangle2D(r.getMinX() - separacion, r.getMinY() - separacion,
                r.getWidth() + separacion * 2, r.getHeight() + separacion * 2);
        return mundo.obstaculoEn(ampliado) == null;
    }
}
