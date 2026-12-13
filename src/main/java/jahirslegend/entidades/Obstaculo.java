package jahirslegend.entidades;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import jahirslegend.motor.Camara;
import jahirslegend.mundo.Mundo;

/**
 * Obstáculo fijo del escenario. Si Jahir choca con él pierde una vida.
 * La caja de colisión es solo la base (tronco, cimientos), así el jugador
 * puede pasar "detrás" de la copa de un árbol, como en una vista superior.
 */
public abstract class Obstaculo extends ObjetoJuego {

    protected final Image imagen;
    protected double transparencia = 1.0;

    protected Obstaculo(Image imagen, double centroX, double baseY, double fraccionAncho, double fraccionAlto) {
        super(centroX - imagen.getWidth() * fraccionAncho / 2,
                baseY - imagen.getHeight() * fraccionAlto,
                imagen.getWidth() * fraccionAncho,
                imagen.getHeight() * fraccionAlto);
        this.imagen = imagen;
    }

    /** Rectángulo de toda la imagen (no solo la base). */
    public Rectangle2D getLimitesImagen() {
        double w = imagen.getWidth();
        double h = imagen.getHeight();
        return new Rectangle2D(getCentroX() - w / 2, y + alto - h, w, h);
    }

    @Override
    public void actualizar(double dt, Mundo mundo) {
        // Si Jahir queda escondido detrás de la imagen, ésta se vuelve semitransparente.
        Jugador j = mundo.getJugador();
        boolean detras = j.getProfundidad() < getProfundidad() && getLimitesImagen().intersects(j.getLimites());
        double objetivo = detras ? 0.55 : 1.0;
        transparencia += (objetivo - transparencia) * Math.min(1, dt * 10);
    }

    @Override
    public void dibujar(GraphicsContext gc, Camara camara) {
        Rectangle2D r = getLimitesImagen();
        gc.setGlobalAlpha(transparencia);
        gc.drawImage(imagen, Math.round(camara.aPantallaX(r.getMinX())), Math.round(camara.aPantallaY(r.getMinY())));
        gc.setGlobalAlpha(1.0);
    }
}
