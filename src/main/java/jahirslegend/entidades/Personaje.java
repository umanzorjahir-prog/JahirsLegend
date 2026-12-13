package jahirslegend.entidades;

import java.util.HashMap;
import java.util.Map;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.paint.Color;
import jahirslegend.motor.Camara;
import jahirslegend.mundo.Mundo;
import jahirslegend.recursos.Animacion;
import jahirslegend.recursos.HojaSprites;

/**
 * Personaje animado con vida: base del jugador y de todos los enemigos.
 */
public abstract class Personaje extends ObjetoJuego {

    private static final ColorAdjust DESTELLO = new ColorAdjust(0, -1, 1, 0);

    protected int vida;
    protected int vidaMaxima;
    protected double velocidad;
    /** true si el personaje mira hacia la izquierda. */
    protected boolean volteado;
    /** true si en el archivo original el sprite mira a la izquierda. */
    protected boolean spriteMiraIzquierda;
    protected final Map<String, Animacion> animaciones = new HashMap<>();
    protected Animacion animacionActual;
    protected String nombreAnimacion = "";
    protected double invulnerable;
    protected double destello;

    /**
     * Crea el personaje con una caja de colisión proporcional al cuerpo visible
     * del sprite, centrada en centroX y con los pies en pieY.
     */
    protected Personaje(double centroX, double pieY, HojaSprites referencia,
                        double fraccionAncho, double fraccionAlto, int vida, double velocidad) {
        super(centroX - referencia.getAnchoVisible() * fraccionAncho / 2,
                pieY - referencia.getAltoVisible() * fraccionAlto,
                referencia.getAnchoVisible() * fraccionAncho,
                referencia.getAltoVisible() * fraccionAlto);
        this.vida = vida;
        this.vidaMaxima = vida;
        this.velocidad = velocidad;
    }

    protected void agregarAnimacion(String nombre, Animacion animacion) {
        animaciones.put(nombre, animacion);
        if (animacionActual == null) {
            animacionActual = animacion;
            nombreAnimacion = nombre;
        }
    }

    protected void cambiarAnimacion(String nombre) {
        if (nombre.equals(nombreAnimacion)) {
            return;
        }
        Animacion a = animaciones.get(nombre);
        if (a != null) {
            a.reiniciar();
            animacionActual = a;
            nombreAnimacion = nombre;
        }
    }

    /** Recibir un punto de daño. */
    public void recibirDanio() {
        recibirDanio(1);
    }

    /** Sobrecarga: recibir una cantidad específica de daño. */
    public void recibirDanio(int cantidad) {
        if (invulnerable > 0 || !estaVivo()) {
            return;
        }
        vida = Math.max(0, vida - cantidad);
        destello = 0.12;
        alRecibirDanio();
        if (vida == 0) {
            alMorir();
        }
    }

    protected void alRecibirDanio() {
    }

    protected abstract void alMorir();

    public boolean estaVivo() {
        return vida > 0;
    }

    protected void actualizarTemporizadores(double dt) {
        invulnerable = Math.max(0, invulnerable - dt);
        destello = Math.max(0, destello - dt);
        if (animacionActual != null) {
            animacionActual.actualizar(dt);
        }
    }

    /**
     * Mueve primero en X y después en Y; si choca con un obstáculo deshace ese
     * eje. Así el personaje se desliza a lo largo de los obstáculos.
     * @return el obstáculo con el que chocó, o null
     */
    protected Obstaculo moverConColision(double dx, double dy, Mundo mundo) {
        Obstaculo choque = null;
        if (dx != 0) {
            x += dx;
            actualizarLimites();
            Obstaculo o = mundo.obstaculoEn(limites);
            if (o != null) {
                x -= dx;
                actualizarLimites();
                choque = o;
            }
        }
        if (dy != 0) {
            y += dy;
            actualizarLimites();
            Obstaculo o = mundo.obstaculoEn(limites);
            if (o != null) {
                y -= dy;
                actualizarLimites();
                choque = o;
            }
        }
        return choque;
    }

    protected boolean debeVoltearse() {
        return volteado != spriteMiraIzquierda;
    }

    /** Sombra ovalada bajo los pies: ayuda a leer la posición en vista superior. */
    protected void dibujarSombra(GraphicsContext gc, Camara camara, double escala) {
        double w = ancho * 1.3 * escala;
        double h = Math.max(6, ancho * 0.35 * escala);
        gc.setFill(Color.rgb(0, 0, 0, 0.28));
        gc.fillOval(camara.aPantallaX(getCentroX()) - w / 2, camara.aPantallaY(y + alto) - h / 2, w, h);
    }

    protected void dibujarSprite(GraphicsContext gc, Camara camara, double elevacion) {
        if (animacionActual == null) {
            return;
        }
        double px = camara.aPantallaX(getCentroX());
        double py = camara.aPantallaY(y + alto) - elevacion;
        if (destello > 0) {
            gc.setEffect(DESTELLO);
        }
        animacionActual.dibujar(gc, px, py, debeVoltearse());
        gc.setEffect(null);
    }

    public int getVida() {
        return vida;
    }

    public int getVidaMaxima() {
        return vidaMaxima;
    }

    public boolean isInvulnerable() {
        return invulnerable > 0;
    }
}
