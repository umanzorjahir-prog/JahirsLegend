package jahirslegend.recursos;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import jahirslegend.motor.Config;

/**
 * Colección central de imágenes. Todas las imágenes se cargan UNA sola vez al
 * iniciar el juego y después solo se obtienen desde este HashMap.
 */
public final class GestorImagenes {

    private static final HashMap<String, Image> IMAGENES = new HashMap<>();
    private static final List<String> FALTANTES = new ArrayList<>();

    private GestorImagenes() {
    }

    /**
     * Lee un PNG del pack. Busca primero dentro del proyecto (resources/assets)
     * y después en una carpeta "assets" junto al ejecutable.
     */
    public static Image cargarArchivo(String rutaRelativa) {
        String ruta = "/" + Config.CARPETA_ASSETS + rutaRelativa;
        try (InputStream in = GestorImagenes.class.getResourceAsStream(ruta)) {
            if (in != null) {
                Image img = new Image(in);
                if (!img.isError() && img.getWidth() > 0) {
                    return img;
                }
            }
        } catch (IOException ignorada) {
            // se intenta la carpeta externa
        }
        Path externo = Paths.get(Config.CARPETA_ASSETS, rutaRelativa.split("/"));
        if (Files.exists(externo)) {
            try (InputStream in = Files.newInputStream(externo)) {
                Image img = new Image(in);
                if (!img.isError() && img.getWidth() > 0) {
                    return img;
                }
            } catch (IOException ignorada) {
                // se reporta como faltante
            }
        }
        if (!FALTANTES.contains(rutaRelativa)) {
            FALTANTES.add(rutaRelativa);
        }
        return null;
    }

    public static void registrar(String clave, Image imagen) {
        IMAGENES.put(clave, imagen);
    }

    public static Image obtener(String clave) {
        Image img = IMAGENES.get(clave);
        return img != null ? img : marcador(16, 16);
    }

    public static boolean existe(String clave) {
        return IMAGENES.containsKey(clave);
    }

    public static List<String> getFaltantes() {
        return FALTANTES;
    }

    public static int getCantidad() {
        return IMAGENES.size();
    }

    /** Escala una imagen con vecino más cercano para conservar el pixel art nítido. */
    public static Image escalar(Image origen, int factor) {
        if (factor <= 1) {
            return origen;
        }
        int w = (int) origen.getWidth();
        int h = (int) origen.getHeight();
        int[] src = Pixeles.leer(origen);
        int nw = w * factor;
        int nh = h * factor;
        int[] dst = new int[nw * nh];
        for (int y = 0; y < nh; y++) {
            int fy = (y / factor) * w;
            int fd = y * nw;
            for (int x = 0; x < nw; x++) {
                dst[fd + x] = src[fy + x / factor];
            }
        }
        return Pixeles.crear(dst, nw, nh);
    }

    /** Recorta una región de la imagen. */
    public static Image recortar(Image origen, int x, int y, int w, int h) {
        return new WritableImage(origen.getPixelReader(), x, y, w, h);
    }

    /** Imagen magenta que reemplaza un archivo faltante (para no detener el juego). */
    public static Image marcador(int w, int h) {
        int[] buf = new int[w * h];
        for (int i = 0; i < buf.length; i++) {
            int x = i % w;
            int y = i / w;
            buf[i] = ((x / 4 + y / 4) % 2 == 0) ? 0xFFFF00FF : 0xFF000000;
        }
        return Pixeles.crear(buf, w, h);
    }
}
