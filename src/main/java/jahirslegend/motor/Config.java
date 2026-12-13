package jahirslegend.motor;

/**
 * Constantes globales del juego. Todas las medidas están en píxeles de pantalla.
 */
public final class Config {

    private Config() {
    }

    public static final String TITULO = "Jahir's Legend";

    /** Tamaño de un tile dentro de Tiles.png (el pack usa tiles de 16x16). */
    public static final int TAM_TILE_ORIGEN = 16;
    /** Escala de pixel art: cada pixel original se dibuja como un bloque de 3x3. */
    public static final int ESCALA = 3;
    /** Tamaño final de un tile en pantalla. */
    public static final int TILE = TAM_TILE_ORIGEN * ESCALA;

    /** Ancho fijo del escenario en tiles (más allá de esto no hay escenario). */
    public static final int COLUMNAS = 16;
    public static final int FILAS_PANTALLA = 15;
    public static final int ANCHO = COLUMNAS * TILE;      // 768
    public static final int ALTO = FILAS_PANTALLA * TILE; // 720

    /** Si el jugador sube por encima de esta línea (en pantalla) el escenario avanza. */
    public static final double LINEA_AVANCE = ALTO * 0.45;

    /** Carpeta de imágenes dentro de resources (o junto al .jar). */
    public static final String CARPETA_ASSETS = "assets/";
    public static final String ARCHIVO_PUNTUACIONES = "puntuaciones.txt";

    public static final int TOTAL_NIVELES = 4;
    public static final int VIDAS_INICIALES = 3;
    public static final int VIDAS_MAXIMAS = 5;

    /** Modo depuración: java -Djahir.debug=true ... (habilita saltar nivel con N). */
    public static final boolean DEBUG = Boolean.getBoolean("jahir.debug");
}
