package jahirslegend.ui;

import java.util.HashMap;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.geometry.VPos;

/** Ayudante para escribir texto con contorno (se lee bien sobre cualquier fondo). */
public final class Texto {

    private static final HashMap<Integer, Font> FUENTES = new HashMap<>();

    private Texto() {
    }

    public static Font fuente(int tam) {
        return FUENTES.computeIfAbsent(tam, t -> Font.font("Monospaced", FontWeight.BOLD, t));
    }

    public static void centrado(GraphicsContext gc, String texto, double x, double y, int tam, Color color) {
        escribir(gc, texto, x, y, tam, color, TextAlignment.CENTER);
    }

    public static void escribir(GraphicsContext gc, String texto, double x, double y, int tam, Color color, TextAlignment alineacion) {
        gc.setFont(fuente(tam));
        gc.setTextAlign(alineacion);
        gc.setTextBaseline(VPos.CENTER);
        gc.setLineWidth(Math.max(3, tam / 6.0));
        gc.setStroke(Color.rgb(15, 10, 25, color.getOpacity()));
        gc.strokeText(texto, x, y);
        gc.setFill(color);
        gc.fillText(texto, x, y);
        gc.setTextAlign(TextAlignment.LEFT);
    }
}
