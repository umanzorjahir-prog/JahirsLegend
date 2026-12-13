package jahirslegend.entidades;

import java.util.ArrayDeque;
import java.util.Deque;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import jahirslegend.motor.Camara;
import jahirslegend.motor.Config;
import jahirslegend.motor.Teclado;
import jahirslegend.mundo.Mundo;
import jahirslegend.recursos.Animacion;
import jahirslegend.recursos.ConfigSprites;
import jahirslegend.recursos.Recursos;

/**
 * Jahir, el héroe. Se mueve en 8 direcciones, dispara cortes de energía hacia
 * arriba, da un salto rápido que lo hace invulnerable un instante y, cuando su
 * barra se llena a punta de golpes, desata el SUPER "Furia del Bosque".
 */
public class Jugador extends Personaje {

    private static final double VELOCIDAD = 245;
    private static final double ENFRIAMIENTO_DISPARO = 0.24;
    private static final double DURACION_SALTO = 0.5;
    private static final double ENFRIAMIENTO_SALTO = 1.0;
    private static final double ALTURA_SALTO = 30;
    public static final double SUPER_MAXIMO = 100;

    private double enfriamientoDisparo;
    private double tiempoAtaque;
    private double tiempoSalto;
    private double enfriamientoSalto;
    private double tiempoPoder;
    private double tiempoMuerto;
    private double energiaSuper;
    private double tiempoSuper;
    private boolean enMovimiento;
    /** Dirección hacia donde mira Jahir (la usa ESPACIO para disparar). */
    private double miraX = 0;
    private double miraY = -1;
    private boolean celebrando;
    private double reloj;

    // estadísticas usadas por el tutorial
    private double distanciaRecorrida;
    private int disparos;
    private int saltos;
    private int supersUsados;

    /** Últimas posiciones durante el salto, para dibujar una estela. */
    private final Deque<double[]> estela = new ArrayDeque<>();

    public Jugador(double centroX, double pieY) {
        super(centroX, pieY, Recursos.hoja("heroe.idle"), 0.55, 0.5, Config.VIDAS_INICIALES, VELOCIDAD);
        vidaMaxima = Config.VIDAS_MAXIMAS;
        spriteMiraIzquierda = ConfigSprites.miraIzquierda("heroe");
        agregarAnimacion("idle", new Animacion(Recursos.hoja("heroe.idle"), 8, true));
        agregarAnimacion("correr", new Animacion(Recursos.hoja("heroe.correr"), 12, true));
        agregarAnimacion("ataque", new Animacion(Recursos.hoja("heroe.ataque"), 22, false));
        agregarAnimacion("muerte", new Animacion(Recursos.hoja("heroe.muerte"), 9, false));
        agregarAnimacion("salto.inicio", new Animacion(Recursos.hoja("heroe.salto.inicio"), 14, false));
        agregarAnimacion("salto.fin", new Animacion(Recursos.hoja("heroe.salto.fin"), 14, false));
        agregarAnimacion("celebrar", new Animacion(Recursos.hoja("heroe.celebrar"), 10, true));
    }

    /** Conserva vidas entre niveles. */
    public void setVida(int vidas) {
        vida = Math.max(1, Math.min(vidaMaxima, vidas));
    }

    @Override
    public void actualizar(double dt, Mundo mundo) {
        actualizarTemporizadores(dt);
        reloj += dt;
        if (!estaVivo()) {
            cambiarAnimacion("muerte");
            tiempoMuerto += dt;
            return;
        }
        if (celebrando) {
            cambiarAnimacion("celebrar");
            return;
        }
        enfriamientoDisparo -= dt;
        enfriamientoSalto -= dt;
        tiempoAtaque -= dt;
        tiempoSalto -= dt;
        tiempoPoder -= dt;
        tiempoSuper -= dt;

        Teclado t = mundo.getTeclado();
        double dx = 0, dy = 0;
        if (t.estaPresionada(KeyCode.A)) dx -= 1;
        if (t.estaPresionada(KeyCode.D)) dx += 1;
        if (t.estaPresionada(KeyCode.W)) dy -= 1;
        if (t.estaPresionada(KeyCode.S)) dy += 1;
        enMovimiento = dx != 0 || dy != 0;
        if (dx != 0 && dy != 0) {
            dx *= Math.sqrt(0.5);
            dy *= Math.sqrt(0.5);
        }
        if (enMovimiento) {
            miraX = dx / Math.hypot(dx, dy);
            miraY = dy / Math.hypot(dx, dy);
        }
        if (dx < 0) volteado = true;
        if (dx > 0) volteado = false;

        double v = velocidad * (estaSaltando() ? 1.4 : 1.0);
        double x0 = x, y0 = y;
        Obstaculo choque = moverConColision(dx * v * dt, dy * v * dt, mundo);
        if (choque != null && !isInvulnerable()) {
            recibirDanio();
            mundo.alChocarObstaculo(this, choque);
        }
        limitarAPantalla(mundo.getCamara());
        distanciaRecorrida += Math.hypot(x - x0, y - y0);

        apuntarYDisparar(t, mundo);
        if (t.fuePresionada(KeyCode.SHIFT, KeyCode.K, KeyCode.X) && enfriamientoSalto <= 0) {
            tiempoSalto = DURACION_SALTO;
            enfriamientoSalto = ENFRIAMIENTO_SALTO;
            invulnerable = Math.max(invulnerable, DURACION_SALTO);
            saltos++;
            cambiarAnimacion("salto.inicio");
            mundo.chispas(getCentroX(), y + alto, Color.rgb(200, 190, 160), 8);
        }
        if (t.fuePresionada(KeyCode.Q, KeyCode.L, KeyCode.C) && superListo()) {
            usarSuper(mundo);
        }
        actualizarEstela();
        elegirAnimacion();
    }

    /**
     * Tres formas de apuntar (disparo en 8 direcciones o libre):
     * FLECHAS = dispara hacia esa dirección (se combinan para diagonales),
     * MOUSE (clic izquierdo) = dispara hacia el cursor,
     * ESPACIO / J / Z = dispara hacia donde mira Jahir.
     */
    private void apuntarYDisparar(Teclado t, Mundo mundo) {
        double ax = 0, ay = 0;
        if (t.estaPresionada(KeyCode.LEFT)) ax -= 1;
        if (t.estaPresionada(KeyCode.RIGHT)) ax += 1;
        if (t.estaPresionada(KeyCode.UP)) ay -= 1;
        if (t.estaPresionada(KeyCode.DOWN)) ay += 1;
        if (ax == 0 && ay == 0 && t.isRatonPresionado()) {
            ax = t.getRatonX() - mundo.getCamara().aPantallaX(getCentroX());
            ay = t.getRatonY() - mundo.getCamara().aPantallaY(getCentroY());
        }
        if (ax == 0 && ay == 0 && t.estaPresionada(KeyCode.SPACE, KeyCode.J, KeyCode.Z)) {
            ax = miraX;
            ay = miraY;
        }
        double largo = Math.hypot(ax, ay);
        if (largo < 0.001) {
            return;
        }
        ax /= largo;
        ay /= largo;
        if (Math.abs(ax) > 0.2) {
            volteado = ax < 0;
        }
        if (enfriamientoDisparo <= 0) {
            disparar(mundo, ax, ay);
        }
    }

    /** Sobrecarga de disparo: hacia una dirección (dx, dy) normalizada. */
    private void disparar(Mundo mundo, double dx, double dy) {
        enfriamientoDisparo = ENFRIAMIENTO_DISPARO;
        tiempoAtaque = Math.max(0.22, animaciones.get("ataque").getDuracion());
        animaciones.get("ataque").reiniciar();
        disparos++;
        double cx = getCentroX() + dx * 18;
        double cy = getCentroY() + dy * 18 - 8;
        double v = Proyectil.VELOCIDAD_JUGADOR;
        mundo.agregar(new Proyectil(cx, cy, dx * v, dy * v, true));
        if (tienePoder()) {
            for (double ang : new double[]{-0.28, 0.28}) {
                double rx = dx * Math.cos(ang) - dy * Math.sin(ang);
                double ry = dx * Math.sin(ang) + dy * Math.cos(ang);
                mundo.agregar(new Proyectil(cx, cy, rx * v, ry * v, true));
            }
        }
        mundo.chispas(cx, cy, Color.rgb(170, 255, 200), 3);
    }

    /** SUPER: Furia del Bosque. */
    private void usarSuper(Mundo mundo) {
        energiaSuper = 0;
        supersUsados++;
        tiempoSuper = 0.8;
        invulnerable = Math.max(invulnerable, 1.6);
        tiempoAtaque = animaciones.get("ataque").getDuracion();
        animaciones.get("ataque").reiniciar();
        mundo.superAtaque(this);
    }

    private void actualizarEstela() {
        if (estaSaltando() || tiempoSuper > 0) {
            estela.addFirst(new double[]{getCentroX(), y + alto});
            while (estela.size() > 5) {
                estela.removeLast();
            }
        } else if (!estela.isEmpty()) {
            estela.removeLast();
        }
    }

    private void elegirAnimacion() {
        if (estaSaltando()) {
            cambiarAnimacion(tiempoSalto > DURACION_SALTO / 2 ? "salto.inicio" : "salto.fin");
        } else if (tiempoAtaque > 0) {
            if (!"ataque".equals(nombreAnimacion)) {
                cambiarAnimacion("ataque");
            }
        } else if (enMovimiento) {
            cambiarAnimacion("correr");
        } else {
            cambiarAnimacion("idle");
        }
    }

    /** No puede salir por los lados ni bajar de la parte inferior de la pantalla. */
    private void limitarAPantalla(Camara camara) {
        double nx = Math.max(0, Math.min(Config.ANCHO - ancho, x));
        double ny = Math.max(camara.getY() + 70, Math.min(camara.getAbajo() - alto - 4, y));
        if (nx != x || ny != y) {
            setPosicion(nx, ny);
        }
    }

    @Override
    protected void alRecibirDanio() {
        invulnerable = 1.6;
    }

    @Override
    protected void alMorir() {
        cambiarAnimacion("muerte");
        invulnerable = 999;
    }

    @Override
    public void dibujar(GraphicsContext gc, Camara camara) {
        double elevacion = 0;
        if (estaSaltando()) {
            double p = 1 - tiempoSalto / DURACION_SALTO;
            elevacion = Math.sin(p * Math.PI) * ALTURA_SALTO;
        }
        dibujarSombra(gc, camara, 1 - elevacion / 90);

        if (superListo() && estaVivo()) {
            double r = ancho * (1.3 + 0.15 * Math.sin(reloj * 8));
            gc.setStroke(Color.rgb(140, 255, 170, 0.75));
            gc.setLineWidth(3);
            gc.strokeOval(camara.aPantallaX(getCentroX()) - r, camara.aPantallaY(y + alto) - r * 0.4, r * 2, r * 0.8);
        }
        if (tienePoder()) {
            double a = 0.22 + 0.1 * Math.sin(tiempoPoder * 10);
            gc.setFill(Color.rgb(255, 220, 90, a));
            double r = ancho * 1.6;
            gc.fillOval(camara.aPantallaX(getCentroX()) - r, camara.aPantallaY(getCentroY()) - r - elevacion, r * 2, r * 2);
        }
        // estela del salto / super
        if (animacionActual != null) {
            int i = 0;
            for (double[] p : estela) {
                i++;
                gc.setGlobalAlpha(0.32 - i * 0.055);
                animacionActual.dibujar(gc, camara.aPantallaX(p[0]), camara.aPantallaY(p[1]) - elevacion, debeVoltearse());
            }
            gc.setGlobalAlpha(1);
        }
        boolean parpadeo = estaVivo() && isInvulnerable() && !estaSaltando() && tiempoSuper <= 0
                && ((int) (invulnerable * 12)) % 2 == 0;
        if (!parpadeo) {
            dibujarSprite(gc, camara, elevacion);
        }
    }

    public void cargarSuper(double cantidad) {
        if (estaVivo()) {
            energiaSuper = Math.min(SUPER_MAXIMO, energiaSuper + cantidad);
        }
    }

    public boolean superListo() {
        return energiaSuper >= SUPER_MAXIMO;
    }

    public double getEnergiaSuper() {
        return energiaSuper;
    }

    public void ganarVida() {
        vida = Math.min(vidaMaxima, vida + 1);
    }

    public void activarPoder(double segundos) {
        tiempoPoder = Math.max(tiempoPoder, segundos);
    }

    public boolean tienePoder() {
        return tiempoPoder > 0;
    }

    public double getTiempoPoder() {
        return Math.max(0, tiempoPoder);
    }

    public boolean estaSaltando() {
        return tiempoSalto > 0;
    }

    public void celebrar() {
        celebrando = true;
        invulnerable = 999;
    }

    public double getDistanciaRecorrida() {
        return distanciaRecorrida;
    }

    public int getDisparos() {
        return disparos;
    }

    public int getSaltos() {
        return saltos;
    }

    public int getSupersUsados() {
        return supersUsados;
    }

    /** true cuando la animación de muerte terminó y pasó una pausa dramática. */
    public boolean derrotaTerminada() {
        return !estaVivo() && animaciones.get("muerte").terminada() && tiempoMuerto > 1.4;
    }
}
