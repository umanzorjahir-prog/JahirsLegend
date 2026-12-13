package jahirslegend.entidades;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import jahirslegend.motor.Camara;
import jahirslegend.mundo.Mundo;

/**
 * Objeto que Jahir puede recolectar. Cada subclase define qué efecto tiene
 * (aplicar) y cómo se ve (dibujarIcono).
 */
public abstract class Item extends ObjetoJuego {

    protected double tiempo;

    protected Item(double centroX, double centroY) {
        super(centroX - 16, centroY - 16, 32, 32);
        tiempo = Math.random() * 3;
    }

    /** Efecto al ser recogido. */
    public abstract void aplicar(Jugador jugador, Mundo mundo);

    protected abstract void dibujarIcono(GraphicsContext gc, double cx, double cy);

    @Override
    public void actualizar(double dt, Mundo mundo) {
        tiempo += dt;
    }

    @Override
    public void dibujar(GraphicsContext gc, Camara camara) {
        double cx = camara.aPantallaX(getCentroX());
        double cy = camara.aPantallaY(getCentroY()) + Math.sin(tiempo * 4) * 4 - 6;
        gc.setFill(Color.rgb(0, 0, 0, 0.25));
        gc.fillOval(cx - 12, camara.aPantallaY(y + alto) - 5, 24, 8);
        dibujarIcono(gc, cx, cy);
    }

    /** Dibuja un patrón de pixel art centrado (usado por los íconos). */
    public static void dibujarPatron(GraphicsContext gc, String[] patron, double cx, double cy, double px, Color... colores) {
        double w = patron[0].length() * px;
        double h = patron.length * px;
        for (int f = 0; f < patron.length; f++) {
            for (int c = 0; c < patron[f].length(); c++) {
                char ch = patron[f].charAt(c);
                if (ch == '.') {
                    continue;
                }
                gc.setFill(colores[Math.min(colores.length - 1, ch - '1')]);
                gc.fillRect(Math.round(cx - w / 2 + c * px), Math.round(cy - h / 2 + f * px), px, px);
            }
        }
    }
}
