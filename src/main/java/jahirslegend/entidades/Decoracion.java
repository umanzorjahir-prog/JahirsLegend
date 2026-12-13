package jahirslegend.entidades;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import jahirslegend.motor.Camara;
import jahirslegend.mundo.Mundo;

/** Adorno del suelo (arbustos, piedritas). No tiene colisión y se pinta debajo de todo. */
public class Decoracion extends ObjetoJuego {

    private final Image imagen;

    public Decoracion(Image imagen, double centroX, double baseY) {
        super(centroX - imagen.getWidth() / 2, baseY - imagen.getHeight(), imagen.getWidth(), imagen.getHeight());
        this.imagen = imagen;
    }

    @Override
    public void actualizar(double dt, Mundo mundo) {
        // es estática
    }

    @Override
    public void dibujar(GraphicsContext gc, Camara camara) {
        gc.drawImage(imagen, Math.round(camara.aPantallaX(x)), Math.round(camara.aPantallaY(y)));
    }

    @Override
    public double getProfundidad() {
        return y - 100000; // siempre debajo de los personajes
    }
}
