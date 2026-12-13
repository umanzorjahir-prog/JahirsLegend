package jahirslegend.entidades;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import jahirslegend.mundo.Mundo;

/** Esencia del Bosque: durante 10 segundos Jahir dispara tres cortes a la vez. */
public class ItemPoder extends Item {

    private static final String[] PATRON = {
        "...1...",
        "..121..",
        "1122211",
        ".12321.",
        "1122211",
        "..121..",
        "...1..."
    };

    public ItemPoder(double centroX, double centroY) {
        super(centroX, centroY);
    }

    @Override
    public void aplicar(Jugador jugador, Mundo mundo) {
        jugador.activarPoder(10);
        mundo.mostrarMensaje("¡Esencia del Bosque! Disparo triple");
    }

    @Override
    protected void dibujarIcono(GraphicsContext gc, double cx, double cy) {
        gc.setFill(Color.rgb(255, 220, 80, 0.25 + 0.1 * Math.sin(tiempo * 8)));
        gc.fillOval(cx - 22, cy - 22, 44, 44);
        dibujarPatron(gc, PATRON, cx, cy, 4, Color.rgb(160, 110, 10), Color.rgb(255, 210, 60), Color.WHITE);
    }
}
