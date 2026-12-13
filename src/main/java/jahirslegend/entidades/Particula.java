package jahirslegend.entidades;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import jahirslegend.motor.Camara;

/** Pequeño cuadrito de efecto visual (chispas, hojas, polvo). No colisiona. */
public class Particula {

    private double x, y, vx, vy, vida;
    private final double vidaInicial;
    private final double tam;
    private final Color color;

    public Particula(double x, double y, Color color) {
        this.x = x;
        this.y = y;
        double ang = Math.random() * Math.PI * 2;
        double vel = 60 + Math.random() * 180;
        this.vx = Math.cos(ang) * vel;
        this.vy = Math.sin(ang) * vel;
        this.vidaInicial = 0.35 + Math.random() * 0.4;
        this.vida = vidaInicial;
        this.tam = 3 + Math.floor(Math.random() * 3) * 2;
        this.color = color;
    }

    public void actualizar(double dt) {
        x += vx * dt;
        y += vy * dt;
        vx *= Math.pow(0.05, dt);
        vy *= Math.pow(0.05, dt);
        vida -= dt;
    }

    public boolean viva() {
        return vida > 0;
    }

    public void dibujar(GraphicsContext gc, Camara camara) {
        gc.setGlobalAlpha(Math.max(0, vida / vidaInicial));
        gc.setFill(color);
        gc.fillRect(Math.round(camara.aPantallaX(x)), Math.round(camara.aPantallaY(y)), tam, tam);
        gc.setGlobalAlpha(1);
    }
}
