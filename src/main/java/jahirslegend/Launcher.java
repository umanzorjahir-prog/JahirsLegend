package jahirslegend;

/**
 * Punto de entrada para el .jar ejecutable. (Una clase que NO extiende
 * Application evita el error "JavaFX runtime components are missing".)
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        JahirsLegend.main(args);
    }
}
