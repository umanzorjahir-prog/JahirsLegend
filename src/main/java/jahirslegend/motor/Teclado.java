package jahirslegend.motor;

import java.util.EnumSet;
import java.util.Set;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;

/**
 * Guarda el estado del teclado. Usar un conjunto de teclas presionadas permite
 * combinar direcciones (diagonales) y disparar al mismo tiempo.
 */
public class Teclado {

    private final Set<KeyCode> presionadas = EnumSet.noneOf(KeyCode.class);
    private final Set<KeyCode> recienPresionadas = EnumSet.noneOf(KeyCode.class);
    /** Últimas letras escritas (para detectar palabras secretas). */
    private final StringBuilder escritas = new StringBuilder();
    private double ratonX;
    private double ratonY;
    private boolean ratonPresionado;
    private long ultimoUsoRaton;

    public void conectar(Scene escena) {
        escena.setOnKeyPressed(e -> {
            if (presionadas.add(e.getCode())) {
                recienPresionadas.add(e.getCode());
            }
            if (e.getCode().isLetterKey()) {
                escritas.append(e.getCode().getName());
                if (escritas.length() > 12) {
                    escritas.delete(0, escritas.length() - 12);
                }
            }
        });
        escena.setOnMouseMoved(e -> moverRaton(e.getX(), e.getY()));
        escena.setOnMouseDragged(e -> moverRaton(e.getX(), e.getY()));
        escena.setOnMousePressed(e -> {
            moverRaton(e.getX(), e.getY());
            if (e.isPrimaryButtonDown()) {
                ratonPresionado = true;
            }
        });
        escena.setOnMouseReleased(e -> ratonPresionado = e.isPrimaryButtonDown());
        escena.setOnKeyReleased(e -> presionadas.remove(e.getCode()));
        escena.getWindow().focusedProperty().addListener((obs, antes, ahora) -> {
            if (!ahora) {
                limpiar();
            }
        });
    }

    /** true mientras alguna de las teclas se mantenga presionada. */
    public boolean estaPresionada(KeyCode... teclas) {
        for (KeyCode k : teclas) {
            if (presionadas.contains(k)) {
                return true;
            }
        }
        return false;
    }

    /** true solo en el cuadro en que se presionó alguna de las teclas. */
    public boolean fuePresionada(KeyCode... teclas) {
        for (KeyCode k : teclas) {
            if (recienPresionadas.contains(k)) {
                return true;
            }
        }
        return false;
    }

    /** Se llama al final de cada cuadro del ciclo de juego. */
    public void finDeCuadro() {
        recienPresionadas.clear();
    }

    public void limpiar() {
        presionadas.clear();
        recienPresionadas.clear();
        ratonPresionado = false;
    }

    private void moverRaton(double x, double y) {
        ratonX = x;
        ratonY = y;
        ultimoUsoRaton = System.nanoTime();
    }

    /** true (una sola vez) si las últimas letras escritas forman la palabra. */
    public boolean consumirSecreto(String palabra) {
        if (escritas.toString().endsWith(palabra)) {
            escritas.setLength(0);
            return true;
        }
        return false;
    }

    public boolean isRatonPresionado() {
        return ratonPresionado;
    }

    public double getRatonX() {
        return ratonX;
    }

    public double getRatonY() {
        return ratonY;
    }

    /** true si el mouse se usó en los últimos 3 segundos (para mostrar la mira). */
    public boolean ratonActivo() {
        return ratonPresionado || (ultimoUsoRaton != 0 && System.nanoTime() - ultimoUsoRaton < 3_000_000_000L);
    }

    /** Usado por las pruebas automáticas. */
    public void simularRaton(double x, double y, boolean presionado) {
        moverRaton(x, y);
        ratonPresionado = presionado;
    }

    public void simularLetra(KeyCode tecla) {
        escritas.append(tecla.getName());
    }

    public void simular(KeyCode tecla, boolean abajo) {
        if (abajo) {
            if (presionadas.add(tecla)) {
                recienPresionadas.add(tecla);
            }
        } else {
            presionadas.remove(tecla);
        }
    }
}
