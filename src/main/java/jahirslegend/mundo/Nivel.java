package jahirslegend.mundo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javafx.scene.paint.Color;

/**
 * Definición de un nivel leída desde un archivo de texto (resources/niveles/nivelN.txt).
 * La aparición de enemigos NO es aleatoria: está planificada con líneas "evento=".
 */
public class Nivel {

    /** Algo que aparece cuando el jugador llega a cierta fila del mapa. */
    public static class Evento {

        public final int fila;
        public final String tipo;
        public final int columna;

        public Evento(int fila, String tipo, int columna) {
            this.fila = fila;
            this.tipo = tipo;
            this.columna = columna;
        }
    }

    private int numero;
    private String nombre = "Nivel";
    private String subtitulo = "";
    private int longitud = 100;
    private long semilla = 1;
    private List<String> arboles = new ArrayList<>(List.of("Green"));
    private boolean edificios;
    private boolean rocas = true;
    private boolean colmenas;
    private double densidad = 1.0;
    private Color tinte = Color.TRANSPARENT;
    private double oscuridad;
    private boolean jefe;
    private boolean tutorial;
    private final List<Evento> eventos = new ArrayList<>();

    public static Nivel cargar(int numero) throws IOException {
        String archivo = "nivel" + numero + ".txt";
        Path externo = Paths.get("niveles", archivo);
        InputStream in = Files.exists(externo)
                ? Files.newInputStream(externo)
                : Nivel.class.getResourceAsStream("/niveles/" + archivo);
        if (in == null) {
            throw new IOException("No se encontró el archivo de nivel " + archivo);
        }
        Nivel n = new Nivel();
        n.numero = numero;
        try (BufferedReader lector = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                n.procesarLinea(linea.trim());
            }
        }
        n.eventos.sort((a, b) -> Integer.compare(a.fila, b.fila));
        for (Evento e : n.eventos) {
            if ("JEFE".equals(e.tipo)) {
                n.jefe = true; // un nivel con jefe siempre termina en su arena
            }
        }
        return n;
    }

    private void procesarLinea(String linea) {
        if (linea.isEmpty() || linea.startsWith("#") || !linea.contains("=")) {
            return;
        }
        String clave = linea.substring(0, linea.indexOf('=')).trim();
        String valor = linea.substring(linea.indexOf('=') + 1).trim();
        switch (clave) {
            case "nombre": nombre = valor; break;
            case "subtitulo": subtitulo = valor; break;
            case "longitud": longitud = Integer.parseInt(valor); break;
            case "semilla": semilla = Long.parseLong(valor); break;
            case "arboles": arboles = new ArrayList<>(Arrays.asList(valor.split("\\s*,\\s*"))); break;
            case "edificios": edificios = esSi(valor); break;
            case "rocas": rocas = esSi(valor); break;
            case "colmenas": colmenas = esSi(valor); break;
            case "densidad": densidad = Double.parseDouble(valor); break;
            case "oscuridad": oscuridad = Double.parseDouble(valor); break;
            case "jefe": jefe = esSi(valor); break;
            case "tutorial": tutorial = esSi(valor); break;
            case "tinte": {
                String[] p = valor.split("\\s*,\\s*");
                tinte = Color.rgb(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]), Double.parseDouble(p[3]));
                break;
            }
            case "evento": {
                String[] p = valor.split("\\s+");
                eventos.add(new Evento(Integer.parseInt(p[0]), p[1].toUpperCase(), Integer.parseInt(p[2])));
                break;
            }
            default:
                System.err.println("[Nivel] Clave desconocida: " + clave);
        }
    }

    private static boolean esSi(String v) {
        return v.equalsIgnoreCase("si") || v.equalsIgnoreCase("sí") || v.equalsIgnoreCase("true");
    }

    public int getNumero() { return numero; }
    public String getNombre() { return nombre; }
    public String getSubtitulo() { return subtitulo; }
    public int getLongitud() { return longitud; }
    public long getSemilla() { return semilla; }
    public List<String> getArboles() { return arboles; }
    public boolean tieneEdificios() { return edificios; }
    public boolean tieneRocas() { return rocas; }
    public boolean tieneColmenas() { return colmenas; }
    public double getDensidad() { return densidad; }
    public Color getTinte() { return tinte; }
    public double getOscuridad() { return oscuridad; }
    public boolean esNivelJefe() { return jefe; }
    public boolean tieneTutorial() { return tutorial; }
    public List<Evento> getEventos() { return eventos; }
}
