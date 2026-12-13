package jahirslegend.entidades;

import jahirslegend.mundo.Mundo;
import jahirslegend.recursos.Animacion;
import jahirslegend.recursos.ConfigSprites;
import jahirslegend.recursos.Recursos;

/**
 * Enemigo 3 - Caracol: lento y resistente. Cuando ve venir un disparo se esconde
 * en su concha y los proyectiles rebotan; hay que esperar a que salga.
 */
public class Caracol extends Enemigo {

    private boolean escondido;
    private double tiempoEscondido;
    private double enfriamiento;
    private double tiempoSaliendo;

    public Caracol(double centroX, double pieY) {
        super(centroX, pieY, Recursos.hoja("caracol.caminar"), 0.75, 0.6, 4, 42, 250);
        spriteMiraIzquierda = ConfigSprites.miraIzquierda("caracol");
        agregarAnimacion("caminar", new Animacion(Recursos.hoja("caracol.caminar"), 8, true));
        agregarAnimacion("esconderse", new Animacion(Recursos.hoja("caracol.esconderse"), 14, false));
        agregarAnimacion("salir", new Animacion(Recursos.hoja("caracol.esconderse"), 14, false, true));
        agregarAnimacion("muerte", new Animacion(Recursos.hoja("caracol.muerte"), 10, false));
    }

    @Override
    protected void comportamiento(double dt, Mundo mundo) {
        Jugador j = mundo.getJugador();
        enfriamiento -= dt;
        if (escondido) {
            tiempoEscondido -= dt;
            if (tiempoEscondido <= 0) {
                escondido = false;
                enfriamiento = 2.2;
                tiempoSaliendo = animaciones.get("salir").getDuracion();
                cambiarAnimacion("salir");
            }
            return;
        }
        if (tiempoSaliendo > 0) {
            tiempoSaliendo -= dt;
            return;
        }
        if (enfriamiento <= 0 && mundo.hayProyectilDelJugadorCerca(getCentroX(), getCentroY(), 150)) {
            escondido = true;
            tiempoEscondido = 1.3;
            cambiarAnimacion("esconderse");
            return;
        }
        cambiarAnimacion("caminar");
        mirarHacia(j);
        double[] d = direccionHacia(j);
        if (moverConColision(d[0] * velocidad * dt, d[1] * velocidad * dt, mundo) != null) {
            moverConColision((d[0] >= 0 ? 1 : -1) * velocidad * dt, 0, mundo);
        }
    }

    @Override
    public boolean bloqueaProyectil() {
        return escondido && !muriendo;
    }

    /** Sobrescritura: el SUPER rompe la defensa de la concha. */
    @Override
    public void alSerGolpeadoPorSuper() {
        escondido = false;
        tiempoSaliendo = 0;
        enfriamiento = 2.0;
    }

    /** Sobrescritura: escondido no recibe daño. */
    @Override
    public void recibirDanio(int cantidad) {
        if (escondido) {
            return;
        }
        super.recibirDanio(cantidad);
    }
}
