package jahirslegend.ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.TextAlignment;
import jahirslegend.entidades.Item;
import jahirslegend.entidades.ItemCorazon;
import jahirslegend.entidades.JefeJabali;
import jahirslegend.entidades.Jugador;
import jahirslegend.motor.Config;
import jahirslegend.mundo.Mundo;

/** Interfaz durante el juego: vidas, barra SUPER, puntaje, combo, mensajes y barra del jefe. */
public class HUD {

    private static final Color BORDE = Color.rgb(255, 214, 110, 0.85);
    private static final Color FONDO = Color.rgb(12, 8, 24, 0.68);
    private double reloj;

    public void dibujar(GraphicsContext gc, Mundo mundo) {
        reloj += 1 / 60.0;
        Jugador j = mundo.getJugador();

        // ---- panel izquierdo: vidas + SUPER
        double anchoPanel = 24 + j.getVidaMaxima() * 34;
        panel(gc, 10, 10, anchoPanel, 70);
        for (int i = 0; i < j.getVidaMaxima(); i++) {
            double cx = 28 + i * 34;
            if (i < j.getVida()) {
                double salto = (j.getVida() == 1) ? Math.abs(Math.sin(reloj * 6)) * 3 : 0;
                Item.dibujarPatron(gc, ItemCorazon.PATRON, cx, 31 - salto, 4, Color.rgb(220, 40, 60), Color.rgb(255, 200, 210));
            } else {
                Item.dibujarPatron(gc, ItemCorazon.PATRON, cx, 31, 4, Color.rgb(50, 40, 65, 0.9));
            }
        }
        double bx = 20, by = 56, bw = anchoPanel - 20, bh = 12;
        double p = j.getEnergiaSuper() / Jugador.SUPER_MAXIMO;
        gc.setFill(Color.rgb(0, 0, 0, 0.6));
        gc.fillRoundRect(bx, by, bw, bh, 6, 6);
        LinearGradient energia = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(60, 200, 120)), new Stop(1, Color.rgb(255, 220, 90)));
        gc.setFill(energia);
        gc.fillRoundRect(bx, by, bw * p, bh, 6, 6);
        if (j.superListo()) {
            double brillo = 0.4 + 0.4 * Math.sin(reloj * 10);
            gc.setStroke(Color.rgb(255, 255, 200, brillo));
            gc.setLineWidth(3);
            gc.strokeRoundRect(bx - 2, by - 2, bw + 4, bh + 4, 8, 8);
            Texto.escribir(gc, "¡SUPER LISTO!  [Q]", 14, 98, 17, Color.rgb(160, 255, 180, 0.7 + 0.3 * Math.sin(reloj * 10)), TextAlignment.LEFT);
        } else {
            gc.setFill(Color.rgb(255, 255, 255, 0.75));
            gc.setFont(Texto.fuente(10));
            gc.setTextAlign(TextAlignment.LEFT);
            gc.setTextBaseline(javafx.geometry.VPos.CENTER);
            gc.fillText("SUPER", bx + 4, by + bh / 2 + 1);
        }
        if (j.tienePoder()) {
            double t = j.getTiempoPoder() / 10.0;
            gc.setFill(Color.rgb(255, 210, 60));
            gc.fillRect(bx, by + bh + 3, bw * t, 3);
        }

        // ---- panel derecho: puntaje
        panel(gc, Config.ANCHO - 190, 10, 180, 70);
        Texto.escribir(gc, String.valueOf(mundo.getPuntaje()), Config.ANCHO - 22, 36, 32, Color.WHITE, TextAlignment.RIGHT);
        Texto.escribir(gc, "Nivel " + mundo.getNivel().getNumero(), Config.ANCHO - 22, 64, 14,
                Color.rgb(255, 230, 160), TextAlignment.RIGHT);
        if (mundo.getCombo() >= 2) {
            int tam = (int) (22 + mundo.getPulsoCombo() * 40);
            Color c = mundo.getCombo() >= 10 ? Color.rgb(255, 120, 80) : Color.rgb(255, 214, 110);
            Texto.escribir(gc, "x" + mundo.getCombo() + " COMBO", Config.ANCHO - 18, 102, tam, c, TextAlignment.RIGHT);
        }

        // ---- mensajes
        String msg = mundo.getMensaje();
        if (!msg.isEmpty()) {
            double a = Math.min(1, mundo.getTiempoMensaje() / 0.4);
            Texto.centrado(gc, msg, Config.ANCHO / 2.0, 140, 24, Color.rgb(255, 245, 200, a));
        }
        if (mundo.getTutorial() != null) {
            mundo.getTutorial().dibujar(gc, mundo.getTeclado());
        }

        // ---- jefe
        JefeJabali jefe = mundo.getJefe();
        if (jefe != null && jefe.isActivo() && jefe.estaActivo()) {
            double w = 520;
            double x = (Config.ANCHO - w) / 2;
            double y = Config.ALTO - 44;
            Texto.centrado(gc, "REY JABALÍ SOMBRÍO", Config.ANCHO / 2.0, y - 16, 18, Color.rgb(230, 190, 255));
            gc.setFill(Color.rgb(0, 0, 0, 0.6));
            gc.fillRoundRect(x - 4, y - 4, w + 8, 24, 8, 8);
            gc.setFill(jefe.getFase() == 3 ? Color.rgb(220, 40, 70) : Color.rgb(150, 60, 210));
            gc.fillRoundRect(x, y, w * jefe.getVida() / (double) jefe.getVidaMaxima(), 16, 6, 6);
            gc.setStroke(BORDE);
            gc.setLineWidth(2);
            gc.strokeRoundRect(x - 4, y - 4, w + 8, 24, 8, 8);
        }
        if (mundo.getTiempoAnuncioJefe() > 0) {
            double a = Math.min(1, mundo.getTiempoAnuncioJefe());
            Texto.centrado(gc, "¡EL REY JABALÍ SOMBRÍO!", Config.ANCHO / 2.0, Config.ALTO / 2.0, 40, Color.rgb(230, 80, 110, a));
        }
    }

    private void panel(GraphicsContext gc, double x, double y, double w, double h) {
        gc.setFill(FONDO);
        gc.fillRoundRect(x, y, w, h, 14, 14);
        gc.setStroke(BORDE);
        gc.setLineWidth(2);
        gc.strokeRoundRect(x, y, w, h, 14, 14);
    }
}
