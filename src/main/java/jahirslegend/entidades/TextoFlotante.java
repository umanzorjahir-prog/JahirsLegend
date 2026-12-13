package jahirslegend.entidades;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import jahirslegend.motor.Camara;
import jahirslegend.ui.Texto;

/** Número o palabra que sube y se desvanece (ej. "+200" al derrotar un enemigo). */
public class TextoFlotante {

    private final String texto;
    private final Color color;
    private final int tam;
    private final double x;
    private double y;
    private double vida = 0.9;

    public TextoFlotante(double x, double y, String texto, Color color, int tam) {
        this.x = x;
        this.y = y;
        this.texto = texto;
        this.color = color;
        this.tam = tam;
    }

    public void actualizar(double dt) {
        y -= 55 * dt;
        vida -= dt;
    }

    public boolean vivo() {
        return vida > 0;
    }

    public void dibujar(GraphicsContext gc, Camara camara) {
        double a = Math.max(0, Math.min(1, vida / 0.4));
        double escala = vida > 0.75 ? 1 + (vida - 0.75) * 2 : 1;
        Texto.centrado(gc, texto, camara.aPantallaX(x), camara.aPantallaY(y), (int) (tam * escala),
                Color.color(color.getRed(), color.getGreen(), color.getBlue(), a));
    }
}
