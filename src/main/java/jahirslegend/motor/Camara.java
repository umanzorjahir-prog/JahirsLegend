package jahirslegend.motor;

import java.util.Random;
import javafx.geometry.Rectangle2D;

/**
 * Cámara de scroll vertical. Solo avanza hacia arriba (y disminuye):
 * una vez que el escenario avanzó, no se puede retroceder.
 */
public class Camara {

    private double y;
    private final double limiteSuperior;
    private double intensidadTemblor;
    private double desfaseX;
    private double desfaseY;
    private final Random azar = new Random();

    public Camara(double yInicial, double limiteSuperior) {
        this.y = yInicial;
        this.limiteSuperior = limiteSuperior;
    }

    /** Avanza la cámara si el objetivo cruzó la línea de avance. Nunca retrocede. */
    public void seguir(double yObjetivo) {
        double deseado = yObjetivo - Config.LINEA_AVANCE;
        if (deseado < y) {
            y = Math.max(limiteSuperior, deseado);
        }
    }

    public void actualizar(double dt) {
        if (intensidadTemblor > 0.1) {
            desfaseX = (azar.nextDouble() * 2 - 1) * intensidadTemblor;
            desfaseY = (azar.nextDouble() * 2 - 1) * intensidadTemblor;
            intensidadTemblor *= Math.pow(0.004, dt);
        } else {
            intensidadTemblor = 0;
            desfaseX = 0;
            desfaseY = 0;
        }
    }

    public void sacudir(double intensidad) {
        intensidadTemblor = Math.max(intensidadTemblor, intensidad);
    }

    public double aPantallaX(double xMundo) {
        return xMundo + desfaseX;
    }

    public double aPantallaY(double yMundo) {
        return yMundo - y + desfaseY;
    }

    public double getY() {
        return y;
    }

    public double getAbajo() {
        return y + Config.ALTO;
    }

    public boolean llegoAlTope() {
        return y <= limiteSuperior + 0.5;
    }

    public boolean esVisible(Rectangle2D r, double margen) {
        return r.getMaxY() >= y - margen && r.getMinY() <= getAbajo() + margen;
    }
}
