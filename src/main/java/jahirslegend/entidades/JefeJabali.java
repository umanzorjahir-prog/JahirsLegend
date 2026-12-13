package jahirslegend.entidades;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import jahirslegend.motor.Camara;
import jahirslegend.motor.Config;
import jahirslegend.mundo.Mundo;

/**
 * Jefe final - El Rey Jabalí Sombrío. Hereda de Jabali (reutiliza sus
 * animaciones y su embestida) pero sobrescribe el comportamiento con 3 fases:
 *  1) persigue y embiste;
 *  2) además invoca abejas desde las colmenas y al chocar lanza ondas sombrías;
 *  3) embiste varias veces seguidas y da pisotones que disparan en círculo.
 */
public class JefeJabali extends Jabali {

    private enum Accion { ESPERAR, RUGIR, PERSEGUIR, PREPARAR, EMBESTIR, ATURDIDO, INVOCAR, PISOTON }

    private static final int VIDA_JEFE = 60;

    private Accion accion = Accion.ESPERAR;
    private double t;
    private double tiempoInvocar = 4;
    private int embestidasSeguidas;
    private boolean accionHecha;
    private double pulso;

    public JefeJabali(double centroX, double pieY) {
        super(centroX, pieY, "jefe", VIDA_JEFE, 80, 5000);
        velocidadEmbestida = 430;
    }

    public int getFase() {
        double p = vida / (double) vidaMaxima;
        return p > 0.66 ? 1 : (p > 0.33 ? 2 : 3);
    }

    public boolean estaActivo() {
        return accion != Accion.ESPERAR;
    }

    @Override
    protected void comportamiento(double dt, Mundo mundo) {
        Jugador j = mundo.getJugador();
        t += dt;
        pulso += dt;
        tiempoInvocar -= dt;
        int fase = getFase();
        switch (accion) {
            case ESPERAR:
                cambiarAnimacion("idle");
                if (mundo.getCamara().llegoAlTope()) {
                    mundo.anunciarJefe();
                    cambiar(Accion.RUGIR);
                }
                break;
            case RUGIR:
                cambiarAnimacion("idle");
                mirarHacia(j);
                mundo.getCamara().sacudir(5);
                if (t > 1.8) {
                    cambiar(Accion.PERSEGUIR);
                }
                break;
            case PERSEGUIR: {
                cambiarAnimacion("caminar");
                mirarHacia(j);
                double v = velocidad + 18 * fase;
                double[] d = direccionHacia(j);
                if (moverConColision(d[0] * v * dt, d[1] * v * dt, mundo) != null) {
                    moverConColision((d[0] >= 0 ? 1 : -1) * v * dt, 0, mundo);
                }
                limitarArena(mundo.getCamara());
                if (t > 2.3 - 0.4 * fase) {
                    if (fase >= 2 && tiempoInvocar <= 0 && mundo.contarAbejas() < 4) {
                        cambiar(Accion.INVOCAR);
                    } else if (fase == 3 && Math.random() < 0.4) {
                        cambiar(Accion.PISOTON);
                    } else {
                        cambiar(Accion.PREPARAR);
                    }
                }
                break;
            }
            case PREPARAR:
                cambiarAnimacion("idle");
                mirarHacia(j);
                if (((int) (t * 12)) % 2 == 0) {
                    destello = 0.04;
                }
                if (t > 0.75 - 0.12 * fase) {
                    double[] d = direccionHacia(j);
                    dirX = d[0];
                    dirY = d[1];
                    cambiar(Accion.EMBESTIR);
                }
                break;
            case EMBESTIR: {
                cambiarAnimacion("correr");
                volteado = dirX < 0;
                double v = velocidadEmbestida + 50 * fase;
                boolean choco = moverConColision(dirX * v * dt, dirY * v * dt, mundo) != null;
                choco |= limitarArena(mundo.getCamara());
                if (choco) {
                    mundo.getCamara().sacudir(14);
                    if (fase >= 2) {
                        ondaSombria(mundo, 8);
                    }
                    cambiar(Accion.ATURDIDO);
                } else if (t > 1.0) {
                    if (fase == 3 && embestidasSeguidas < 2) {
                        embestidasSeguidas++;
                        cambiar(Accion.PREPARAR);
                    } else {
                        embestidasSeguidas = 0;
                        cambiar(Accion.PERSEGUIR);
                    }
                }
                break;
            }
            case ATURDIDO:
                cambiarAnimacion("idle");
                if (t > 1.2 - 0.2 * fase) {
                    embestidasSeguidas = 0;
                    cambiar(Accion.PERSEGUIR);
                }
                break;
            case INVOCAR:
                cambiarAnimacion("idle");
                if (!accionHecha && t > 0.6) {
                    accionHecha = true;
                    int n = 0;
                    for (Obstaculo c : mundo.getColmenas()) {
                        if (n++ >= 2) {
                            break;
                        }
                        mundo.agregar(new Abeja(c.getCentroX(), c.getY() - 10));
                    }
                    mundo.mostrarMensaje("¡El Rey llama a las abejas!");
                    tiempoInvocar = 8;
                }
                if (t > 1.1) {
                    cambiar(Accion.PERSEGUIR);
                }
                break;
            case PISOTON:
            default:
                cambiarAnimacion("idle");
                if (!accionHecha && t > 0.55) {
                    accionHecha = true;
                    mundo.getCamara().sacudir(16);
                    ondaSombria(mundo, 12);
                }
                if (t > 1.1) {
                    cambiar(Accion.PERSEGUIR);
                }
                break;
        }
    }

    /** Lanza proyectiles sombríos en círculo. */
    private void ondaSombria(Mundo mundo, int cantidad) {
        double desfase = Math.random() * Math.PI;
        for (int i = 0; i < cantidad; i++) {
            double ang = desfase + i * Math.PI * 2 / cantidad;
            mundo.agregar(new Proyectil(getCentroX(), getCentroY(), Math.cos(ang) * 230, Math.sin(ang) * 230, false));
        }
    }

    private void cambiar(Accion nueva) {
        accion = nueva;
        t = 0;
        accionHecha = false;
    }

    private boolean limitarArena(Camara camara) {
        double nx = Math.max(0, Math.min(Config.ANCHO - ancho, x));
        double ny = Math.max(camara.getY() + 80, Math.min(camara.getAbajo() - alto - 4, y));
        if (nx != x || ny != y) {
            setPosicion(nx, ny);
            return true;
        }
        return false;
    }

    /** Sobrescritura: el jefe es demasiado pesado para ser empujado. */
    @Override
    public void empujar(double dx, double dy, Mundo mundo) {
    }

    /** Sobrescritura: es invulnerable mientras se presenta. */
    @Override
    public void recibirDanio(int cantidad) {
        if (accion == Accion.ESPERAR || accion == Accion.RUGIR) {
            return;
        }
        super.recibirDanio(cantidad);
    }

    @Override
    public void dibujar(GraphicsContext gc, Camara camara) {
        if (!muriendo) {
            double r = ancho * (0.9 + 0.08 * Math.sin(pulso * 4));
            Color aura = getFase() == 3 ? Color.rgb(200, 30, 60, 0.30) : Color.rgb(120, 40, 170, 0.28);
            gc.setFill(aura);
            gc.fillOval(camara.aPantallaX(getCentroX()) - r, camara.aPantallaY(y + alto) - r * 0.45, r * 2, r * 0.9);
        }
        super.dibujar(gc, camara);
    }
}
