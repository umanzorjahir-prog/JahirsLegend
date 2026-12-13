package jahirslegend.entidades;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import jahirslegend.motor.Camara;
import jahirslegend.mundo.Mundo;

/**
 * Proyectil. Los de Jahir son "cortes de energía" que viajan hacia arriba; los del
 * jefe son orbes sombríos. Ambos se dibujan con código.
 */
public class Proyectil extends ObjetoJuego {

    public static final double VELOCIDAD_JUGADOR = 640;

    private final double vx;
    private final double vy;
    private final boolean delJugador;
    private final int danio;
    private double tiempo;

    /** Disparo recto hacia arriba (el disparo normal del jugador). */
    public Proyectil(double centroX, double centroY, boolean delJugador) {
        this(centroX, centroY, 0, -VELOCIDAD_JUGADOR, delJugador);
    }

    /** Sobrecarga: disparo con cualquier dirección. */
    public Proyectil(double centroX, double centroY, double vx, double vy, boolean delJugador) {
        super(centroX - (delJugador ? 9 : 10), centroY - (delJugador ? 12 : 10),
                delJugador ? 18 : 20, delJugador ? 24 : 20);
        this.vx = vx;
        this.vy = vy;
        this.delJugador = delJugador;
        this.danio = 1;
    }

    @Override
    public void actualizar(double dt, Mundo mundo) {
        tiempo += dt;
        setPosicion(x + vx * dt, y + vy * dt);
        Camara c = mundo.getCamara();
        if (y + alto < c.getY() - 20 || y > c.getAbajo() + 20 || x < -40 || x > 820) {
            desactivar();
        }
    }

    @Override
    public void dibujar(GraphicsContext gc, Camara camara) {
        double cx = camara.aPantallaX(getCentroX());
        double cy = camara.aPantallaY(getCentroY());
        if (delJugador) {
            double ang = Math.toDegrees(Math.atan2(vx, -vy));
            gc.save();
            gc.translate(cx, cy);
            gc.rotate(ang);
            gc.setFill(Color.rgb(120, 255, 170, 0.30));
            gc.fillOval(-16, -16, 32, 32);
            gc.setFill(Color.rgb(190, 255, 210, 0.95));
            gc.fillArc(-15, -12, 30, 26, 15, 150, ArcType.CHORD);
            gc.setFill(Color.rgb(40, 200, 120, 1));
            gc.fillArc(-11, -6, 22, 18, 25, 130, ArcType.CHORD);
            gc.restore();
        } else {
            double r = 10 + Math.sin(tiempo * 18) * 2;
            gc.setFill(Color.rgb(150, 50, 220, 0.35));
            gc.fillOval(cx - r * 1.6, cy - r * 1.6, r * 3.2, r * 3.2);
            gc.setFill(Color.rgb(40, 10, 60));
            gc.fillOval(cx - r, cy - r, r * 2, r * 2);
            gc.setFill(Color.rgb(220, 120, 255));
            gc.fillOval(cx - r * 0.4, cy - r * 0.4, r * 0.8, r * 0.8);
        }
    }

    @Override
    public double getProfundidad() {
        return y + alto + 1000; // siempre encima del resto
    }

    public boolean esDelJugador() {
        return delJugador;
    }

    public double getVx() {
        return vx;
    }

    public double getVy() {
        return vy;
    }

    public int getDanio() {
        return danio;
    }
}
