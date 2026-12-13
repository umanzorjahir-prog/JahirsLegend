package jahirslegend.entidades;

import jahirslegend.motor.Config;
import jahirslegend.mundo.Mundo;
import jahirslegend.recursos.Animacion;
import jahirslegend.recursos.ConfigSprites;
import jahirslegend.recursos.Recursos;

/**
 * Enemigo 1 - Jabalí: camina hacia Jahir y, cuando está cerca, se prepara y embiste
 * en línea recta a gran velocidad.
 */
public class Jabali extends Enemigo {

    protected enum Estado { ACERCARSE, PREPARAR, EMBESTIR, DESCANSAR }

    protected Estado estado = Estado.ACERCARSE;
    protected double tiempoEstado;
    protected double dirX;
    protected double dirY;
    protected double enfriamiento = 1.0;
    protected double velocidadEmbestida = 360;

    public Jabali(double centroX, double pieY) {
        this(centroX, pieY, "jabali", 3, 85, 200);
    }

    /** Constructor protegido que reutiliza el jefe con otras hojas de sprites. */
    protected Jabali(double centroX, double pieY, String prefijo, int vida, double velocidad, int puntos) {
        super(centroX, pieY, Recursos.hoja(prefijo + ".idle"), 0.62, 0.55, vida, velocidad, puntos);
        spriteMiraIzquierda = ConfigSprites.miraIzquierda("jabali");
        agregarAnimacion("idle", new Animacion(Recursos.hoja(prefijo + ".idle"), 8, true));
        agregarAnimacion("caminar", new Animacion(Recursos.hoja(prefijo + ".caminar"), 10, true));
        agregarAnimacion("correr", new Animacion(Recursos.hoja(prefijo + ".correr"), 14, true));
        agregarAnimacion("muerte", new Animacion(Recursos.hoja(prefijo + ".golpe"), 10, false));
        blancas.put("idle", new Animacion(Recursos.hoja(prefijo + ".blanco.idle"), 8, true));
        blancas.put("caminar", new Animacion(Recursos.hoja(prefijo + ".blanco.caminar"), 10, true));
        blancas.put("correr", new Animacion(Recursos.hoja(prefijo + ".blanco.correr"), 14, true));
        blancas.put("muerte", new Animacion(Recursos.hoja(prefijo + ".blanco.golpe"), 10, false));
    }

    @Override
    protected void comportamiento(double dt, Mundo mundo) {
        Jugador j = mundo.getJugador();
        tiempoEstado += dt;
        enfriamiento -= dt;
        switch (estado) {
            case ACERCARSE: {
                cambiarAnimacion("caminar");
                mirarHacia(j);
                double[] d = direccionHacia(j);
                if (moverConColision(d[0] * velocidad * dt, d[1] * velocidad * dt, mundo) != null) {
                    // rodea el obstáculo moviéndose de lado
                    moverConColision((d[0] >= 0 ? 1 : -1) * velocidad * dt, 0, mundo);
                }
                if (enfriamiento <= 0 && distanciaA(j) < 280) {
                    cambiarEstado(Estado.PREPARAR);
                }
                break;
            }
            case PREPARAR: {
                cambiarAnimacion("idle");
                mirarHacia(j);
                if (((int) (tiempoEstado * 10)) % 2 == 0) {
                    destello = 0.05;
                }
                if (tiempoEstado > 0.55) {
                    double[] d = direccionHacia(j);
                    dirX = d[0];
                    dirY = d[1];
                    cambiarEstado(Estado.EMBESTIR);
                }
                break;
            }
            case EMBESTIR: {
                cambiarAnimacion("correr");
                volteado = dirX < 0;
                boolean choco = moverConColision(dirX * velocidadEmbestida * dt, dirY * velocidadEmbestida * dt, mundo) != null;
                choco |= limitarAlEscenario();
                if (choco || tiempoEstado > 0.85) {
                    alTerminarEmbestida(mundo, choco);
                    cambiarEstado(Estado.DESCANSAR);
                }
                break;
            }
            case DESCANSAR:
            default: {
                cambiarAnimacion("idle");
                if (tiempoEstado > 0.7) {
                    enfriamiento = 1.6;
                    cambiarEstado(Estado.ACERCARSE);
                }
                break;
            }
        }
    }

    /** Punto de extensión: el jefe sobrescribe esto para hacer temblar el suelo. */
    protected void alTerminarEmbestida(Mundo mundo, boolean choco) {
    }

    protected void cambiarEstado(Estado nuevo) {
        estado = nuevo;
        tiempoEstado = 0;
    }

    /** Mantiene al jabalí dentro del ancho del escenario. @return true si tocó un borde */
    protected boolean limitarAlEscenario() {
        double nx = Math.max(0, Math.min(Config.ANCHO - ancho, x));
        if (nx != x) {
            setPosicion(nx, y);
            return true;
        }
        return false;
    }
}
