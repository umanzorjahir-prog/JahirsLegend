package jahirslegend.entidades;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import jahirslegend.mundo.Mundo;

/** Gema del bosque: puntos extra. */
public class ItemGema extends Item {

    private static final String[] PATRON = {
        "..111..",
        ".12221.",
        "1222331",
        "1223331",
        ".13331.",
        "..131..",
        "...1..."
    };

    public ItemGema(double centroX, double centroY) {
        super(centroX, centroY);
    }

    @Override
    public void aplicar(Jugador jugador, Mundo mundo) {
        mundo.sumarPuntos(500);
        mundo.mostrarMensaje("+500");
    }

    @Override
    protected void dibujarIcono(GraphicsContext gc, double cx, double cy) {
        double brillo = 0.2 + 0.1 * Math.sin(tiempo * 6);
        gc.setFill(Color.rgb(90, 220, 255, brillo));
        gc.fillOval(cx - 20, cy - 20, 40, 40);
        dibujarPatron(gc, PATRON, cx, cy, 4, Color.rgb(20, 90, 140), Color.rgb(170, 250, 255), Color.rgb(40, 170, 230));
    }
}
