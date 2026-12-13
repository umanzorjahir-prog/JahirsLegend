package jahirslegend.recursos;

import javafx.scene.canvas.GraphicsContext;

/**
 * Reproduce los frames de una HojaSprites a cierta velocidad. Cada personaje
 * tiene sus propias instancias (su propio tiempo), pero comparten la hoja.
 */
public class Animacion {

    private final HojaSprites hoja;
    private final double duracionFrame;
    private final boolean ciclica;
    private final boolean invertida;
    private double tiempo;

    public Animacion(HojaSprites hoja, double fps, boolean ciclica) {
        this(hoja, fps, ciclica, false);
    }

    /** Sobrecarga: permite reproducir la animación al revés (ej. el caracol saliendo de su concha). */
    public Animacion(HojaSprites hoja, double fps, boolean ciclica, boolean invertida) {
        this.hoja = hoja;
        this.duracionFrame = 1.0 / Math.max(1, fps);
        this.ciclica = ciclica;
        this.invertida = invertida;
    }

    public void actualizar(double dt) {
        tiempo += dt;
    }

    public void reiniciar() {
        tiempo = 0;
    }

    public int getFrameActual() {
        int n = hoja.getFrames();
        int f = (int) (tiempo / duracionFrame);
        f = ciclica ? f % n : Math.min(f, n - 1);
        return invertida ? n - 1 - f : f;
    }

    public boolean terminada() {
        return !ciclica && tiempo >= getDuracion();
    }

    public double getDuracion() {
        return hoja.getFrames() * duracionFrame;
    }

    public HojaSprites getHoja() {
        return hoja;
    }

    public void dibujar(GraphicsContext gc, double pivoteX, double pieY, boolean volteado) {
        hoja.dibujarFrame(gc, getFrameActual(), pivoteX, pieY, volteado);
    }
}
