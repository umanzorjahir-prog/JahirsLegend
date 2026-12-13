package jahirslegend.entidades;

import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import jahirslegend.motor.Camara;
import jahirslegend.mundo.Mundo;

/**
 * Clase base de todo lo que existe dentro del escenario. Cada objeto guarda su
 * posición (x, y) en coordenadas del mundo y un Rectangle2D para las colisiones.
 */
public abstract class ObjetoJuego {

    protected double x;
    protected double y;
    protected double ancho;
    protected double alto;
    protected boolean activo = true;
    /** Caja de colisión, instanciada a partir de las dimensiones del objeto. */
    protected Rectangle2D limites;

    protected ObjetoJuego(double x, double y, double ancho, double alto) {
        this.x = x;
        this.y = y;
        this.ancho = Math.max(1, ancho);
        this.alto = Math.max(1, alto);
        actualizarLimites();
    }

    protected final void actualizarLimites() {
        limites = new Rectangle2D(x, y, ancho, alto);
    }

    /** Cada tipo de objeto define su propio comportamiento en cada cuadro. */
    public abstract void actualizar(double dt, Mundo mundo);

    /** Cada tipo de objeto define cómo se pinta. */
    public abstract void dibujar(GraphicsContext gc, Camara camara);

    public boolean colisionaCon(ObjetoJuego otro) {
        return activo && otro.activo && limites.intersects(otro.limites);
    }

    public void setPosicion(double nuevoX, double nuevoY) {
        x = nuevoX;
        y = nuevoY;
        actualizarLimites();
    }

    /** Sobrecarga de setPosicion usando un punto. */
    public void setPosicion(Point2D punto) {
        setPosicion(punto.getX(), punto.getY());
    }

    /** Valor usado para ordenar el dibujo: lo que está más abajo se pinta encima. */
    public double getProfundidad() {
        return y + alto;
    }

    public void dibujarDepuracion(GraphicsContext gc, Camara camara) {
        gc.setStroke(Color.LIME);
        gc.setLineWidth(1);
        gc.strokeRect(camara.aPantallaX(x), camara.aPantallaY(y), ancho, alto);
    }

    public Rectangle2D getLimites() {
        return limites;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getAncho() {
        return ancho;
    }

    public double getAlto() {
        return alto;
    }

    public double getCentroX() {
        return x + ancho / 2;
    }

    public double getCentroY() {
        return y + alto / 2;
    }

    public boolean isActivo() {
        return activo;
    }

    public void desactivar() {
        activo = false;
    }
}
