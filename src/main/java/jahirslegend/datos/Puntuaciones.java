package jahirslegend.datos;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Las 10 mejores puntuaciones, guardadas en un archivo de texto simple con una
 * línea por registro: nombre;puntos
 */
public class Puntuaciones {

    public static final int MAXIMO = 10;

    /** Un registro de la tabla. */
    public static class Registro {

        private final String nombre;
        private final int puntos;

        public Registro(String nombre, int puntos) {
            this.nombre = nombre;
            this.puntos = puntos;
        }

        public String getNombre() {
            return nombre;
        }

        public int getPuntos() {
            return puntos;
        }
    }

    private final Path archivo;
    private final List<Registro> registros = new ArrayList<>();

    public Puntuaciones(String nombreArchivo) {
        this.archivo = Paths.get(nombreArchivo);
        cargar();
    }

    public final void cargar() {
        registros.clear();
        if (!Files.exists(archivo)) {
            return;
        }
        try (BufferedReader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                String[] partes = linea.split(";");
                if (partes.length == 2) {
                    try {
                        registros.add(new Registro(partes[0].trim(), Integer.parseInt(partes[1].trim())));
                    } catch (NumberFormatException e) {
                        System.err.println("[Puntuaciones] Línea inválida: " + linea);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("[Puntuaciones] No se pudo leer: " + e.getMessage());
        }
        ordenar();
    }

    public void guardar() {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            for (Registro r : registros) {
                escritor.write(r.getNombre() + ";" + r.getPuntos());
                escritor.newLine();
            }
        } catch (IOException e) {
            System.err.println("[Puntuaciones] No se pudo guardar: " + e.getMessage());
        }
    }

    /** true si el puntaje entra en el top 10. */
    public boolean califica(int puntos) {
        return puntos > 0 && (registros.size() < MAXIMO || puntos > registros.get(registros.size() - 1).getPuntos());
    }

    /** Agrega, ordena, recorta a 10 y guarda. @return posición (0-9) o -1 */
    public int agregar(String nombre, int puntos) {
        String limpio = nombre == null ? "" : nombre.replace(";", "").replace("\n", "").trim();
        if (limpio.isEmpty()) {
            limpio = "Anónimo";
        }
        if (limpio.length() > 14) {
            limpio = limpio.substring(0, 14);
        }
        Registro nuevo = new Registro(limpio, puntos);
        registros.add(nuevo);
        ordenar();
        guardar();
        return registros.indexOf(nuevo);
    }

    private void ordenar() {
        registros.sort((a, b) -> Integer.compare(b.getPuntos(), a.getPuntos()));
        while (registros.size() > MAXIMO) {
            registros.remove(registros.size() - 1);
        }
    }

    public List<Registro> getRegistros() {
        return registros;
    }
}
