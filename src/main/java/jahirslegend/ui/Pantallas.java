package jahirslegend.ui;

import java.util.List;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import jahirslegend.datos.Puntuaciones;
import jahirslegend.motor.Config;
import jahirslegend.mundo.Nivel;
import jahirslegend.recursos.GestorImagenes;
import jahirslegend.recursos.HojaSprites;
import jahirslegend.recursos.Recursos;

/** Pantallas fuera del juego: menú, controles, intros, fin del juego y récords. */
public class Pantallas {

    private static final Color DORADO = Color.rgb(255, 214, 110);
    private static final Color CREMA = Color.rgb(255, 245, 220);

    /** Pinta un fondo del pack cubriendo toda la ventana, con un paneo lento. */
    public void fondo(GraphicsContext gc, String clave, double tiempo, double oscurecer) {
        if (GestorImagenes.existe(clave)) {
            Image img = GestorImagenes.obtener(clave);
            double esc = Math.max(Config.ANCHO / img.getWidth(), Config.ALTO / img.getHeight());
            double w = img.getWidth() * esc;
            double h = img.getHeight() * esc;
            double sobra = w - Config.ANCHO;
            double x = sobra > 0 ? -sobra * (0.5 + 0.5 * Math.sin(tiempo * 0.08)) : 0;
            gc.drawImage(img, Math.round(x), Math.round((Config.ALTO - h) / 2), w, h);
        } else {
            gc.setFill(Color.rgb(25, 45, 35));
            gc.fillRect(0, 0, Config.ANCHO, Config.ALTO);
        }
        gc.setFill(Color.rgb(8, 5, 18, oscurecer));
        gc.fillRect(0, 0, Config.ANCHO, Config.ALTO);
    }

    private void heroe(GraphicsContext gc, String clave, double tiempo, double x, double pie) {
        if (Recursos.tieneHoja(clave)) {
            HojaSprites h = Recursos.hoja(clave);
            h.dibujarFrame(gc, (int) (tiempo * 9) % h.getFrames(), x, pie, false);
        }
    }

    private void titulo(GraphicsContext gc, double y, double tiempo) {
        double flota = Math.sin(tiempo * 2) * 4;
        Texto.centrado(gc, "JAHIR'S LEGEND", Config.ANCHO / 2.0, y + flota, 64, DORADO);
        Texto.centrado(gc, "La leyenda de Altobosque", Config.ANCHO / 2.0, y + 52 + flota, 20, CREMA);
    }

    public void menu(GraphicsContext gc, double tiempo, String[] opciones, int seleccion) {
        fondo(gc, "fondo.menu", tiempo, 0.25);
        titulo(gc, 150, tiempo);
        for (int i = 0; i < opciones.length; i++) {
            boolean sel = i == seleccion;
            String txt = sel ? "> " + opciones[i] + " <" : opciones[i];
            Texto.centrado(gc, txt, Config.ANCHO / 2.0, 310 + i * 48, sel ? 28 : 24, sel ? DORADO : CREMA);
        }
        heroe(gc, "heroe.idle", tiempo, Config.ANCHO / 2.0, Config.ALTO - 70);
        Texto.centrado(gc, "Flechas/WASD para elegir - ENTER para aceptar", Config.ANCHO / 2.0, Config.ALTO - 30, 14,
                Color.rgb(220, 220, 220, 0.8));
    }

    public void seleccionNivel(GraphicsContext gc, Nivel[] niveles, int seleccion, double tiempo) {
        fondo(gc, "fondo.bosque", tiempo, 0.5);
        Texto.centrado(gc, "SELECCIONA UN NIVEL", Config.ANCHO / 2.0, 90, 38, DORADO);
        for (int i = 0; i < niveles.length; i++) {
            if (niveles[i] == null) {
                continue;
            }
            boolean sel = i == seleccion;
            double y = 175 + i * 92;
            gc.setFill(sel ? Color.rgb(40, 28, 10, 0.75) : Color.rgb(10, 8, 20, 0.55));
            gc.fillRoundRect(110, y - 34, Config.ANCHO - 220, 74, 16, 16);
            gc.setStroke(sel ? DORADO : Color.rgb(120, 110, 140, 0.7));
            gc.setLineWidth(sel ? 3 : 1.5);
            gc.strokeRoundRect(110, y - 34, Config.ANCHO - 220, 74, 16, 16);
            String etiqueta = "Nivel " + (i + 1) + (niveles[i].esNivelJefe() ? "  (JEFE)" : "");
            Texto.escribir(gc, etiqueta, 135, y - 12, 15, sel ? DORADO : Color.rgb(200, 190, 220), TextAlignment.LEFT);
            Texto.escribir(gc, niveles[i].getNombre(), 135, y + 14, 24, sel ? Color.WHITE : CREMA, TextAlignment.LEFT);
        }
        Nivel n = niveles[seleccion];
        if (n != null) {
            Texto.centrado(gc, n.getSubtitulo(), Config.ANCHO / 2.0, 560, 15, Color.rgb(235, 235, 235));
        }
        heroe(gc, "heroe.correr", tiempo, Config.ANCHO / 2.0, 650);
        Texto.centrado(gc, "Flechas para elegir - ENTER para jugar - ESC para volver", Config.ANCHO / 2.0, Config.ALTO - 30, 14,
                Color.rgb(220, 220, 220, 0.85));
    }

    public void controles(GraphicsContext gc, double tiempo) {
        fondo(gc, "fondo.bosque", tiempo, 0.55);
        Texto.centrado(gc, "CONTROLES", Config.ANCHO / 2.0, 90, 40, DORADO);
        String[][] filas = {
            {"Moverse (8 direcciones)", "W A S D"},
            {"Disparar en 8 direcciones", "FLECHAS"},
            {"Disparar hacia el cursor", "CLIC del mouse"},
            {"Disparar hacia donde miras", "ESPACIO / J"},
            {"Salto rápido (esquiva)", "SHIFT / K / X"},
            {"SUPER: Furia del Bosque", "Q / L / C"},
            {"Pausa", "P / ESC"},
        };
        for (int i = 0; i < filas.length; i++) {
            double y = 150 + i * 42;
            Texto.escribir(gc, filas[i][0], 90, y, 20, CREMA, TextAlignment.LEFT);
            Texto.escribir(gc, filas[i][1], Config.ANCHO - 90, y, 20, DORADO, TextAlignment.RIGHT);
        }
        String[] reglas = {
            "Cada golpe llena la barra SUPER; los combos dan más puntos.",
            "Chocar con un obstáculo o un enemigo cuesta una vida.",
            "Corazón: +1 vida   Gema: +500   Esencia: disparo triple",
            "Llega al portal de luz para pasar de nivel."
        };
        for (int i = 0; i < reglas.length; i++) {
            Texto.centrado(gc, reglas[i], Config.ANCHO / 2.0, 500 + i * 30, 15, Color.rgb(230, 230, 230));
        }
        Texto.centrado(gc, "ENTER para volver", Config.ANCHO / 2.0, Config.ALTO - 40, 16, DORADO);
    }

    public void introNivel(GraphicsContext gc, Nivel nivel, double tiempo) {
        fondo(gc, nivel.esNivelJefe() ? "fondo.menu" : "fondo.bosque", tiempo, nivel.esNivelJefe() ? 0.55 : 0.35);
        double a = Math.min(1, tiempo * 2);
        Texto.centrado(gc, "NIVEL " + nivel.getNumero(), Config.ANCHO / 2.0, 250, 30, Color.rgb(255, 245, 220, a));
        Texto.centrado(gc, nivel.getNombre(), Config.ANCHO / 2.0, 310, 42, Color.rgb(255, 214, 110, a));
        Texto.centrado(gc, nivel.getSubtitulo(), Config.ANCHO / 2.0, 370, 18, Color.rgb(235, 235, 235, a));
        heroe(gc, "heroe.correr", tiempo, Config.ANCHO / 2.0, 520);
        if (tiempo > 1.0) {
            Texto.centrado(gc, "ENTER para comenzar", Config.ANCHO / 2.0, Config.ALTO - 60, 18, CREMA);
        }
    }

    public void nivelCompletado(GraphicsContext gc, int numero, int puntaje, double tiempo) {
        fondo(gc, "fondo.bosque", tiempo, 0.4);
        Texto.centrado(gc, "¡NIVEL " + numero + " COMPLETADO!", Config.ANCHO / 2.0, 240, 40, DORADO);
        Texto.centrado(gc, "Puntaje: " + puntaje, Config.ANCHO / 2.0, 310, 26, CREMA);
        heroe(gc, "heroe.celebrar", tiempo, Config.ANCHO / 2.0, 480);
        if (tiempo > 1.0) {
            Texto.centrado(gc, "ENTER para continuar", Config.ANCHO / 2.0, Config.ALTO - 60, 18, CREMA);
        }
    }

    public void finDelJuego(GraphicsContext gc, boolean victoria, int puntaje, double tiempo, boolean puedeContinuar) {
        if (victoria) {
            fondo(gc, "fondo.menu", tiempo, 0.3);
            Texto.centrado(gc, "¡VICTORIA!", Config.ANCHO / 2.0, 190, 60, DORADO);
            Texto.centrado(gc, "Jahir derrotó al Rey Jabalí Sombrío", Config.ANCHO / 2.0, 255, 22, CREMA);
            Texto.centrado(gc, "y la paz volvió a Altobosque.", Config.ANCHO / 2.0, 285, 22, CREMA);
            heroe(gc, "heroe.celebrar", tiempo, Config.ANCHO / 2.0, 480);
        } else {
            fondo(gc, "fondo.bosque", tiempo, 0.65);
            Texto.centrado(gc, "FIN DEL JUEGO", Config.ANCHO / 2.0, 220, 56, Color.rgb(230, 80, 90));
            Texto.centrado(gc, "El bosque sigue en peligro...", Config.ANCHO / 2.0, 285, 22, CREMA);
        }
        Texto.centrado(gc, "Puntaje final: " + puntaje, Config.ANCHO / 2.0, 560, 30, CREMA);
        if (puedeContinuar) {
            Texto.centrado(gc, "ENTER para ver las mejores puntuaciones", Config.ANCHO / 2.0, Config.ALTO - 50, 18, DORADO);
        }
    }

    public void puntuaciones(GraphicsContext gc, List<Puntuaciones.Registro> lista, int resaltado, double tiempo) {
        fondo(gc, "fondo.bosque", tiempo, 0.6);
        Texto.centrado(gc, "MEJORES PUNTUACIONES", Config.ANCHO / 2.0, 80, 38, DORADO);
        if (lista.isEmpty()) {
            Texto.centrado(gc, "Aún no hay récords. ¡Sé el primero!", Config.ANCHO / 2.0, 300, 22, CREMA);
        }
        for (int i = 0; i < lista.size(); i++) {
            Puntuaciones.Registro r = lista.get(i);
            double y = 150 + i * 44;
            Color c = i == resaltado ? DORADO : CREMA;
            Texto.escribir(gc, (i + 1) + ".", 170, y, 22, c, TextAlignment.RIGHT);
            Texto.escribir(gc, r.getNombre(), 195, y, 22, c, TextAlignment.LEFT);
            Texto.escribir(gc, String.valueOf(r.getPuntos()), Config.ANCHO - 170, y, 22, c, TextAlignment.RIGHT);
        }
        Texto.centrado(gc, "ENTER para volver al menú", Config.ANCHO / 2.0, Config.ALTO - 40, 16, DORADO);
    }

    /** Pantalla secreta (escribe JAHIR durante el juego o en el menú). */
    public void secreto(GraphicsContext gc, double t) {
        gc.setFill(Color.rgb(8, 5, 18, Math.min(0.8, t * 2)));
        gc.fillRect(0, 0, Config.ANCHO, Config.ALTO);
        double cx = Config.ANCHO / 2.0;
        double cy = 330;
        // rayos dorados girando detrás del héroe
        gc.save();
        gc.translate(cx, cy);
        gc.rotate(t * 25);
        for (int i = 0; i < 12; i++) {
            gc.setFill(Color.rgb(255, 214, 110, 0.10));
            gc.fillPolygon(new double[]{0, -40, 40}, new double[]{0, -520, -520}, 3);
            gc.rotate(30);
        }
        gc.restore();
        // confeti
        Color[] colores = {Color.rgb(255, 214, 110), Color.rgb(140, 255, 170), Color.rgb(255, 120, 140),
            Color.rgb(120, 200, 255), Color.rgb(230, 160, 255)};
        for (int i = 0; i < 140; i++) {
            double a = (i * 0.6180339887) % 1.0;
            double b = (i * 0.4142135623) % 1.0;
            double x = a * Config.ANCHO + Math.sin(t * 2 + i) * 18;
            double y = ((b * (Config.ALTO + 40)) + t * (90 + b * 140)) % (Config.ALTO + 40) - 20;
            double ancho = 4 + 4 * Math.abs(Math.sin(t * 6 + i));
            gc.setFill(colores[i % colores.length]);
            gc.fillRect(x, y, ancho, 9);
        }
        // fuegos artificiales
        for (int k = 0; k < 3; k++) {
            double ciclo = (t + k * 0.5) % 1.5;
            int n = (int) ((t + k * 0.5) / 1.5) * 3 + k;
            double fx = 120 + ((n * 0.7548776662) % 1.0) * (Config.ANCHO - 240);
            double fy = 120 + ((n * 0.5698402910) % 1.0) * 260;
            double r = ciclo * 110;
            gc.setFill(Color.color(colores[n % colores.length].getRed(), colores[n % colores.length].getGreen(),
                    colores[n % colores.length].getBlue(), Math.max(0, 1 - ciclo / 1.5)));
            for (int i = 0; i < 16; i++) {
                double ang = i * Math.PI / 8;
                gc.fillRect(fx + Math.cos(ang) * r - 3, fy + Math.sin(ang) * r - 3, 6, 6);
            }
        }
        // Jahir celebrando en grande
        if (Recursos.tieneHoja("heroe.celebrar")) {
            HojaSprites h = Recursos.hoja("heroe.celebrar");
            gc.save();
            gc.translate(cx, cy + 60 - Math.abs(Math.sin(t * 5)) * 20);
            gc.scale(2, 2);
            h.dibujarFrame(gc, (int) (t * 10) % h.getFrames(), 0, 0, false);
            gc.restore();
        }
        Texto.centrado(gc, "¡ENCONTRASTE EL SECRETO DE JAHIR!", cx, 90, 22, Color.rgb(140, 255, 170));
        double entrada = Math.min(1, t * 1.5);
        Texto.centrado(gc, "Profe, le metí duro a esto.", cx, 470, 34, Color.rgb(255, 214, 110, entrada));
        Texto.centrado(gc, "¡Espero que le guste!", cx, 520, 34, Color.rgb(255, 245, 220, entrada));
        Texto.centrado(gc, "— Jahir's Legend —", cx, 575, 18, Color.rgb(220, 200, 255, entrada));
        if (t > 1.2) {
            Texto.centrado(gc, "ENTER para continuar", cx, Config.ALTO - 40, 16, Color.rgb(255, 214, 110));
        }
    }

    public void pausa(GraphicsContext gc) {
        gc.setFill(Color.rgb(5, 5, 15, 0.6));
        gc.fillRect(0, 0, Config.ANCHO, Config.ALTO);
        Texto.centrado(gc, "PAUSA", Config.ANCHO / 2.0, Config.ALTO / 2.0 - 30, 50, DORADO);
        Texto.centrado(gc, "P / ESC: continuar      Q: volver al menú", Config.ANCHO / 2.0, Config.ALTO / 2.0 + 30, 18, CREMA);
    }

    public void error(GraphicsContext gc, List<String> faltantes) {
        gc.setFill(Color.rgb(30, 10, 20));
        gc.fillRect(0, 0, Config.ANCHO, Config.ALTO);
        Texto.centrado(gc, "Faltan imágenes del pack", Config.ANCHO / 2.0, 60, 30, Color.rgb(255, 120, 120));
        Texto.centrado(gc, "Copia el pack en src/main/resources/assets (ver README.md)", Config.ANCHO / 2.0, 100, 15, CREMA);
        for (int i = 0; i < faltantes.size() && i < 22; i++) {
            Texto.escribir(gc, "assets/" + faltantes.get(i), 40, 150 + i * 24, 14, CREMA, TextAlignment.LEFT);
        }
        Texto.centrado(gc, "ENTER: jugar de todos modos (con marcadores)   ESC: salir", Config.ANCHO / 2.0, Config.ALTO - 30, 14, DORADO);
    }
}
