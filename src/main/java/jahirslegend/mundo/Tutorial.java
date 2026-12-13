package jahirslegend.mundo;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import jahirslegend.entidades.Jugador;
import jahirslegend.motor.Config;
import jahirslegend.motor.Teclado;
import jahirslegend.ui.Texto;

/**
 * Demo interactiva de los controles en el primer nivel. Muestra las teclas
 * dibujadas (se hunden cuando las presionas) y avanza cuando el jugador
 * realiza cada acción.
 */
public class Tutorial {

    private static final String[] TITULOS = {"MUÉVETE", "DISPARA EN 8 DIRECCIONES", "SALTO RÁPIDO", "¡SUPER!", "TU MISIÓN"};
    private static final String[] TEXTOS = {
        "Camina con W A S D y sube por el sendero.",
        "Apunta con las FLECHAS o con el MOUSE. ESPACIO dispara hacia donde miras.",
        "Salta para esquivar: durante el salto nada te hace daño.",
        "Cada golpe llena la barra SUPER. ¡Ya está llena: pruébala!",
        "Llega al portal de luz. Chocar con obstáculos o enemigos cuesta una vida."
    };

    private int paso;
    private double tiempoPaso;
    private double tiempoBien;
    private boolean terminado;

    public void actualizar(double dt, Mundo mundo) {
        if (terminado) {
            return;
        }
        tiempoPaso += dt;
        tiempoBien -= dt;
        Jugador j = mundo.getJugador();
        switch (paso) {
            case 0:
                if (j.getDistanciaRecorrida() > 180 && tiempoPaso > 1.5) avanzar(mundo);
                break;
            case 1:
                if (j.getDisparos() >= 4 && tiempoPaso > 1.5) avanzar(mundo);
                break;
            case 2:
                if (j.getSaltos() >= 1 && tiempoPaso > 1.0) avanzar(mundo);
                break;
            case 3:
                if ((j.getSupersUsados() >= 1 && tiempoPaso > 1.0) || tiempoPaso > 15) avanzar(mundo);
                break;
            default:
                if (tiempoPaso > 5) terminado = true;
                break;
        }
    }

    private void avanzar(Mundo mundo) {
        paso++;
        tiempoPaso = 0;
        tiempoBien = 0.9;
        if (paso == 3) {
            mundo.getJugador().cargarSuper(Jugador.SUPER_MAXIMO); // super gratis para probarlo
        }
    }

    public int getPaso() {
        return paso;
    }

    public boolean isTerminado() {
        return terminado;
    }

    public void dibujar(GraphicsContext gc, Teclado t) {
        if (terminado) {
            return;
        }
        double w = 560, h = 165;
        double x = (Config.ANCHO - w) / 2, y = 170;
        double aparicion = Math.min(1, tiempoPaso * 4);
        gc.setGlobalAlpha(aparicion);
        gc.setFill(Color.rgb(12, 8, 24, 0.78));
        gc.fillRoundRect(x, y, w, h, 18, 18);
        gc.setStroke(Color.rgb(255, 214, 110, 0.9));
        gc.setLineWidth(2);
        gc.strokeRoundRect(x, y, w, h, 18, 18);

        Texto.centrado(gc, TITULOS[paso], Config.ANCHO / 2.0, y + 24, 22, Color.rgb(255, 214, 110));
        Texto.centrado(gc, TEXTOS[paso], Config.ANCHO / 2.0, y + 52, 14, Color.rgb(245, 240, 225));

        double ky = y + 76;
        double cx = Config.ANCHO / 2.0;
        switch (paso) {
            case 0:
                tecla(gc, t, "W", cx, ky, 40, KeyCode.W);
                tecla(gc, t, "A", cx - 45, ky + 37, 40, KeyCode.A);
                tecla(gc, t, "S", cx, ky + 37, 40, KeyCode.S);
                tecla(gc, t, "D", cx + 45, ky + 37, 40, KeyCode.D);
                break;
            case 1:
                flecha(gc, t, cx - 170, ky, 0, KeyCode.UP);
                flecha(gc, t, cx - 215, ky + 37, 3, KeyCode.LEFT);
                flecha(gc, t, cx - 170, ky + 37, 2, KeyCode.DOWN);
                flecha(gc, t, cx - 125, ky + 37, 1, KeyCode.RIGHT);
                raton(gc, t, cx, ky + 4);
                tecla(gc, t, "ESPACIO", cx + 165, ky + 22, 150, KeyCode.SPACE);
                break;
            case 2:
                tecla(gc, t, "SHIFT", cx - 40, ky + 14, 120, KeyCode.SHIFT);
                tecla(gc, t, "K", cx + 80, ky + 14, 40, KeyCode.K);
                break;
            case 3:
                tecla(gc, t, "Q", cx, ky + 14, 56, KeyCode.Q);
                break;
            default:
                Texto.centrado(gc, "¡Mucha suerte, Jahir!", cx, ky + 34, 20, Color.rgb(140, 255, 170));
                break;
        }
        for (int i = 0; i < TITULOS.length; i++) {
            gc.setFill(i <= paso ? Color.rgb(255, 214, 110) : Color.rgb(90, 80, 110));
            gc.fillOval(x + w - 20 - (TITULOS.length - i) * 14, y + h - 18, 8, 8);
        }
        if (tiempoBien > 0) {
            Texto.escribir(gc, "¡Bien!", x + 18, y + 24, 18, Color.rgb(140, 255, 170, Math.min(1, tiempoBien * 2)), TextAlignment.LEFT);
        }
        gc.setGlobalAlpha(1);
    }

    /** Dibuja una tecla; cx es el centro. Se hunde si está presionada. */
    private void tecla(GraphicsContext gc, Teclado t, String texto, double cx, double y, double w, KeyCode codigo) {
        boolean abajo = t.estaPresionada(codigo);
        double h = 34;
        double x = cx - w / 2;
        double hundir = abajo ? 4 : 0;
        gc.setFill(Color.rgb(40, 34, 55));
        gc.fillRoundRect(x, y + 4, w, h, 8, 8);
        gc.setFill(abajo ? Color.rgb(255, 214, 110) : Color.rgb(225, 220, 235));
        gc.fillRoundRect(x, y + hundir, w, h - 2, 8, 8);
        gc.setFill(abajo ? Color.rgb(60, 40, 10) : Color.rgb(40, 34, 55));
        gc.setFont(Texto.fuente(texto.length() > 1 ? 14 : 18));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(javafx.geometry.VPos.CENTER);
        gc.fillText(texto, cx, y + hundir + h / 2 - 1);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    /** Dibujo de un mouse; el botón izquierdo se ilumina al hacer clic. */
    private void raton(GraphicsContext gc, Teclado t, double cx, double y) {
        double w = 40, h = 60;
        gc.setFill(Color.rgb(225, 220, 235));
        gc.fillRoundRect(cx - w / 2, y, w, h, 20, 20);
        gc.setFill(t.isRatonPresionado() ? Color.rgb(255, 214, 110) : Color.rgb(190, 185, 205));
        gc.fillRoundRect(cx - w / 2 + 3, y + 3, w / 2 - 4, h / 2 - 6, 10, 10);
        gc.setStroke(Color.rgb(40, 34, 55));
        gc.setLineWidth(2);
        gc.strokeLine(cx, y + 2, cx, y + h / 2 - 2);
        gc.strokeRoundRect(cx - w / 2, y, w, h, 20, 20);
    }

    /** Tecla de flecha. dir: 0 arriba, 1 derecha, 2 abajo, 3 izquierda. */
    private void flecha(GraphicsContext gc, Teclado t, double cx, double y, int dir, KeyCode codigo) {
        tecla(gc, t, "", cx, y, 40, codigo);
        double hundir = t.estaPresionada(codigo) ? 4 : 0;
        double my = y + hundir + 16;
        double s = 8;
        double[][] puntas = {
            {cx, my - s, cx - s, my + s * 0.6, cx + s, my + s * 0.6},
            {cx + s, my, cx - s * 0.6, my - s, cx - s * 0.6, my + s},
            {cx, my + s, cx - s, my - s * 0.6, cx + s, my - s * 0.6},
            {cx - s, my, cx + s * 0.6, my - s, cx + s * 0.6, my + s}
        };
        double[] p = puntas[dir];
        gc.setFill(Color.rgb(40, 34, 55));
        gc.fillPolygon(new double[]{p[0], p[2], p[4]}, new double[]{p[1], p[3], p[5]}, 3);
    }
}
