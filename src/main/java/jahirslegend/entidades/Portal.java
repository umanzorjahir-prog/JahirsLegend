package jahirslegend.entidades;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import jahirslegend.motor.Camara;
import jahirslegend.mundo.Mundo;

/** Portal de luz al final de cada nivel: al tocarlo se pasa al siguiente. */
public class Portal extends ObjetoJuego {

    private double tiempo;

    public Portal(double centroX, double centroY) {
        super(centroX - 40, centroY - 40, 80, 80);
    }

    @Override
    public void actualizar(double dt, Mundo mundo) {
        tiempo += dt;
    }

    @Override
    public void dibujar(GraphicsContext gc, Camara camara) {
        double cx = camara.aPantallaX(getCentroX());
        double cy = camara.aPantallaY(getCentroY());
        for (int i = 4; i >= 1; i--) {
            double r = 18 + i * 12 + Math.sin(tiempo * 3 + i) * 4;
            gc.setFill(Color.rgb(255, 230, 140, 0.12 + 0.05 * (4 - i)));
            gc.fillOval(cx - r, cy - r * 1.25, r * 2, r * 2.5);
        }
        gc.setFill(Color.rgb(255, 250, 220, 0.9));
        gc.fillOval(cx - 16, cy - 22, 32, 44);
        for (int i = 0; i < 8; i++) {
            double a = tiempo * 1.5 + i * Math.PI / 4;
            double r = 44 + Math.sin(tiempo * 2 + i) * 6;
            gc.setFill(Color.rgb(255, 240, 160, 0.8));
            gc.fillRect(cx + Math.cos(a) * r - 2, cy + Math.sin(a) * r * 1.2 - 2, 4, 4);
        }
    }

    @Override
    public double getProfundidad() {
        return y - 50000;
    }
}
