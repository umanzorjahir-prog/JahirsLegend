package jahirslegend.entidades;

import jahirslegend.mundo.Mundo;
import jahirslegend.recursos.Animacion;
import jahirslegend.recursos.ConfigSprites;
import jahirslegend.recursos.Recursos;

/**
 * Enemigo 2 - Abeja: vuela directo hacia Jahir zigzagueando. Como vuela,
 * los obstáculos no la detienen. Es frágil pero rápida.
 */
public class Abeja extends Enemigo {

    private double fase;

    public Abeja(double centroX, double pieY) {
        super(centroX, pieY, Recursos.hoja("abeja.volar"), 0.7, 0.7, 1, 150, 150);
        spriteMiraIzquierda = ConfigSprites.miraIzquierda("abeja");
        agregarAnimacion("volar", new Animacion(Recursos.hoja("abeja.volar"), 14, true));
        agregarAnimacion("ataque", new Animacion(Recursos.hoja("abeja.ataque"), 14, true));
        agregarAnimacion("muerte", new Animacion(Recursos.hoja("abeja.golpe"), 12, false));
        fase = Math.random() * Math.PI * 2;
    }

    @Override
    protected void comportamiento(double dt, Mundo mundo) {
        Jugador j = mundo.getJugador();
        fase += dt * 6;
        double[] d = direccionHacia(j);
        // movimiento perpendicular para zigzaguear
        double zig = Math.sin(fase) * 0.6;
        double vx = d[0] - d[1] * zig;
        double vy = d[1] + d[0] * zig;
        setPosicion(x + vx * velocidad * dt, y + vy * velocidad * dt);
        mirarHacia(j);
        cambiarAnimacion(distanciaA(j) < 90 ? "ataque" : "volar");
    }

    @Override
    protected double getElevacion() {
        return muriendo ? 0 : 18 + Math.sin(fase * 0.5) * 4;
    }

    @Override
    public boolean esVolador() {
        return true;
    }
}
