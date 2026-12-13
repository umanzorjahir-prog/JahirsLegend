package jahirslegend.recursos;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Lee config/sprites.properties. Permite corregir a mano la cantidad de frames
 * de una hoja o la orientación original de un personaje sin tocar el código.
 */
public final class ConfigSprites {

    private static final Properties PROPS = new Properties();

    private ConfigSprites() {
    }

    public static void cargar() {
        try (InputStream in = ConfigSprites.class.getResourceAsStream("/config/sprites.properties")) {
            if (in != null) {
                PROPS.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            System.err.println("[Config] No se pudo leer sprites.properties: " + e.getMessage());
        }
        Path externo = Paths.get("config", "sprites.properties");
        if (Files.exists(externo)) {
            try (InputStream in = Files.newInputStream(externo)) {
                PROPS.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            } catch (IOException e) {
                System.err.println("[Config] No se pudo leer " + externo + ": " + e.getMessage());
            }
        }
    }

    /** Frames forzados para una hoja (0 = detectar automáticamente). */
    public static int frames(String ruta) {
        String v = PROPS.getProperty("frames." + ruta.replace(' ', '_'));
        if (v == null) {
            return 0;
        }
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** true si los sprites de ese grupo miran a la izquierda en el archivo original. */
    public static boolean miraIzquierda(String grupo) {
        return Boolean.parseBoolean(PROPS.getProperty("mira_izquierda." + grupo, "false").trim());
    }

    public static boolean activado(String clave, boolean porDefecto) {
        return Boolean.parseBoolean(PROPS.getProperty(clave, String.valueOf(porDefecto)).trim());
    }
}
