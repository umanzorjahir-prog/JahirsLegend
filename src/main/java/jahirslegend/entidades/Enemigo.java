package jahirslegend.entidades;

import java.util.HashMap;
import java.util.Map;
import javafx.scene.canvas.GraphicsContext;
import jahirslegend.motor.Camara;
import jahirslegend.mundo.Mundo;
import jahirslegend.recursos.Animacion;
import jahirslegend.recursos.HojaSprites;

/**
 * Base de todos los enemigos. Su movimiento siempre es hacia el jugador; cada
 * subclase define su propio comportamiento sobrescribiendo comportamiento().
 */
public abstract class Enemigo extends Personaje {

    protected final int puntos;
    protected boolean muriendo;
    private boolean recompensaEntregada;
    /** Versiones blancas de las animaciones (si el pack las trae) para el destello de golpe. */
    protected final Map<String, Animacion> blancas = new HashMap<>();

    protected Enemigo(double centroX, double pieY, HojaSprites referencia, double fraccionAncho,
                      double fraccionAlto, int vida, double velocidad, int puntos) {
        super(centroX, pieY, referencia, fraccionAncho, fraccionAlto, vida, velocidad);
        this.puntos = puntos;
    }

    @Override
    public void actualizar(double dt, Mundo mundo) {
        actualizarTemporizadores(dt);
        for (Animacion a : blancas.values()) {
            a.actualizar(dt);
        }
        if (muriendo) {
            if (animacionActual == null || animacionActual.terminada()) {
                desactivar();
            }
            return;
        }
        comportamiento(dt, mundo);
        // si el jugador lo dejó muy atrás, se elimina
        if (y > mundo.getCamara().getAbajo() + 220) {
            desactivar();
        }
    }

    /** Lógica propia de cada enemigo. */
    protected abstract void comportamiento(double dt, Mundo mundo);

    /** Dirección normalizada desde este enemigo hacia el jugador. */
    protected double[] direccionHacia(ObjetoJuego objetivo) {
        double dx = objetivo.getCentroX() - getCentroX();
        double dy = objetivo.getCentroY() - getCentroY();
        double d = Math.hypot(dx, dy);
        if (d < 0.001) {
            return new double[]{0, 0};
        }
        return new double[]{dx / d, dy / d};
    }

    protected double distanciaA(ObjetoJuego o) {
        return Math.hypot(o.getCentroX() - getCentroX(), o.getCentroY() - getCentroY());
    }

    protected void mirarHacia(ObjetoJuego o) {
        volteado = o.getCentroX() < getCentroX();
    }

    @Override
    protected void alMorir() {
        muriendo = true;
        cambiarAnimacion("muerte");
    }

    @Override
    public void dibujar(GraphicsContext gc, Camara camara) {
        if (!muriendo) {
            dibujarSombra(gc, camara, 1);
        }
        Animacion blanca = blancas.get(nombreAnimacion);
        if (destello > 0 && blanca != null && animacionActual != null) {
            blanca.getHoja().dibujarFrame(gc, animacionActual.getFrameActual(),
                    camara.aPantallaX(getCentroX()), camara.aPantallaY(y + alto), debeVoltearse());
        } else {
            dibujarSprite(gc, camara, getElevacion());
        }
    }

    /** Altura a la que se dibuja el sprite (las abejas vuelan). */
    protected double getElevacion() {
        return 0;
    }

    /** Retroceso al recibir un golpe. Los voladores no chocan con obstáculos. */
    public void empujar(double dx, double dy, Mundo mundo) {
        if (muriendo) {
            return;
        }
        if (esVolador()) {
            setPosicion(x + dx, y + dy);
        } else {
            moverConColision(dx, dy, mundo);
        }
    }

    /** Se llama antes del daño del SUPER; cada enemigo puede reaccionar distinto. */
    public void alSerGolpeadoPorSuper() {
    }

    /** Entrega los puntos solo una vez. */
    public boolean reclamarRecompensa() {
        if (!estaVivo() && !recompensaEntregada) {
            recompensaEntregada = true;
            return true;
        }
        return false;
    }

    public boolean puedeDaniar() {
        return !muriendo && estaVivo();
    }

    /** true si el proyectil rebota sin hacer daño (caracol escondido). */
    public boolean bloqueaProyectil() {
        return false;
    }

    public boolean esVolador() {
        return false;
    }

    public int getPuntos() {
        return puntos;
    }

    public boolean isMuriendo() {
        return muriendo;
    }
}
