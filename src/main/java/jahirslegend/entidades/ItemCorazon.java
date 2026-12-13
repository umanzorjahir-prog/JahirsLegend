package jahirslegend.entidades;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import jahirslegend.mundo.Mundo;

/** Corazón: devuelve una vida (o da puntos si ya tiene el máximo). */
public class ItemCorazon extends Item {

    public static final String[] PATRON = {
        ".11.11.",
        "1221111",
        "1211111",
        "1111111",
        ".11111.",
        "..111..",
        "...1..."
    };

    public ItemCorazon(double centroX, double centroY) {
        super(centroX, centroY);
    }

    @Override
    public void aplicar(Jugador jugador, Mundo mundo) {
        if (jugador.getVida() < jugador.getVidaMaxima()) {
            jugador.ganarVida();
            mundo.mostrarMensaje("+1 vida");
        } else {
            mundo.sumarPuntos(300);
            mundo.mostrarMensaje("+300");
        }
    }

    @Override
    protected void dibujarIcono(GraphicsContext gc, double cx, double cy) {
        gc.setFill(Color.rgb(255, 80, 100, 0.25));
        gc.fillOval(cx - 20, cy - 20, 40, 40);
        dibujarPatron(gc, PATRON, cx, cy, 4, Color.rgb(220, 40, 60), Color.rgb(255, 200, 210));
    }
}
