package jahirslegend.recursos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import jahirslegend.motor.Config;

/**
 * Carga, en la fase inicial, todos los recursos gráficos del pack
 * "Legacy Fantasy - High Forest" y los deja disponibles por clave.
 */
public final class Recursos {

    private static final HashMap<String, HojaSprites> HOJAS = new HashMap<>();
    private static final HashMap<String, List<Image>> GRUPOS = new HashMap<>();
    public static final String[] COLORES_ARBOL = {"Green", "Yellow", "Golden", "Red", "Dark"};
    private static boolean cargado;

    private Recursos() {
    }

    public static void cargarTodo() {
        if (cargado) {
            return;
        }
        ConfigSprites.cargar();

        // ---------- Héroe: Jahir (Character) ----------
        HojaSprites idle = HojaSprites.cargarConAlturaMaxima("Character/Idle/Idle-Sheet.png", 84);
        registrarHoja("heroe.idle", idle);
        int e = idle.getEscala();
        hoja("heroe.correr", "Character/Run/Run-Sheet.png", e, 0);
        hoja("heroe.ataque", "Character/Attack-01/Attack-01-Sheet.png", e, 0);
        hoja("heroe.muerte", "Character/Dead/Dead-Sheet.png", e, 0);
        hoja("heroe.salto.inicio", "Character/Jump-Start/Jump-Start-Sheet.png", e, 0);
        hoja("heroe.salto.fin", "Character/Jump-End/Jump-End-Sheet.png", e, 0);
        hoja("heroe.celebrar", "Character/Jumlp-All/Jump-All-Sheet.png", e, 0);

        // ---------- Enemigo 1: Jabalí (Boar) ----------
        HojaSprites jIdle = HojaSprites.cargarConAlturaMaxima("Mob/Boar/Idle/Idle-Sheet.png", 72);
        registrarHoja("jabali.idle", jIdle);
        int ej = jIdle.getEscala();
        HojaSprites jCam = hoja("jabali.caminar", "Mob/Boar/Walk/Walk-Base-Sheet.png", ej, 0);
        HojaSprites jRun = hoja("jabali.correr", "Mob/Boar/Run/Run-Sheet.png", ej, 0);
        HojaSprites jHit = hoja("jabali.golpe", "Mob/Boar/Hit-Vanish/Hit-Sheet.png", ej, 0);
        hoja("jabali.blanco.idle", "Mob/Boar/Idle/Idle-Sheet-White.png", ej, jIdle.getFrames());
        hoja("jabali.blanco.caminar", "Mob/Boar/Walk/Walk-Base-Sheet-White.png", ej, jCam.getFrames());
        hoja("jabali.blanco.correr", "Mob/Boar/Run/Run-Sheet-White.png", ej, jRun.getFrames());
        hoja("jabali.blanco.golpe", "Mob/Boar/Hit-Vanish/Hit-Sheet-White.png", ej, jHit.getFrames());

        // ---------- Jefe: Rey Jabalí Sombrío (variantes Black del Boar) ----------
        double altoBase = jIdle.getAltoVisible() / ej;
        int eb = 7;
        while (eb > 2 && altoBase * eb > 230) {
            eb--;
        }
        hoja("jefe.idle", "Mob/Boar/Idle/Idle-Sheet-export-Back.png", eb, jIdle.getFrames());
        hoja("jefe.caminar", "Mob/Boar/Walk/Walk-Base-SheetBlack.png", eb, jCam.getFrames());
        hoja("jefe.correr", "Mob/Boar/Run/Run-Sheet-Black.png", eb, jRun.getFrames());
        hoja("jefe.golpe", "Mob/Boar/Hit-Vanish/Hit-Sheet-Black.png", eb, jHit.getFrames());
        hoja("jefe.blanco.idle", "Mob/Boar/Idle/Idle-Sheet-White.png", eb, jIdle.getFrames());
        hoja("jefe.blanco.caminar", "Mob/Boar/Walk/Walk-Base-Sheet-White.png", eb, jCam.getFrames());
        hoja("jefe.blanco.correr", "Mob/Boar/Run/Run-Sheet-White.png", eb, jRun.getFrames());
        hoja("jefe.blanco.golpe", "Mob/Boar/Hit-Vanish/Hit-Sheet-White.png", eb, jHit.getFrames());

        // ---------- Enemigo 2: Abeja (Small Bee) ----------
        HojaSprites fly = HojaSprites.cargarConAlturaMaxima("Mob/Small Bee/Fly/Fly-Sheet.png", 54);
        registrarHoja("abeja.volar", fly);
        hoja("abeja.ataque", "Mob/Small Bee/Attack/Attack-Sheet.png", fly.getEscala(), 0);
        hoja("abeja.golpe", "Mob/Small Bee/Hit/Hit-Sheet.png", fly.getEscala(), 0);

        // ---------- Enemigo 3: Caracol (Snail) ----------
        HojaSprites walk = HojaSprites.cargarConAlturaMaxima("Mob/Snail/walk-Sheet.png", 60);
        registrarHoja("caracol.caminar", walk);
        hoja("caracol.esconderse", "Mob/Snail/Hide-Sheet.png", walk.getEscala(), 0);
        hoja("caracol.muerte", "Mob/Snail/Dead-Sheet.png", walk.getEscala(), 0);

        // ---------- Escenario ----------
        for (String color : COLORES_ARBOL) {
            Image img = GestorImagenes.cargarArchivo("Trees/" + color + "-Tree.png");
            List<ExtractorSprites.Region> regiones = ExtractorSprites.buscar(img, 3, 150);
            List<Image> arboles = new ArrayList<>();
            int max = regiones.isEmpty() ? 0 : regiones.get(0).pixeles;
            for (ExtractorSprites.Region r : regiones) {
                if (r.pixeles >= max * 0.5 && arboles.size() < 3) {
                    arboles.add(escalarHasta(ExtractorSprites.recortar(img, r), r.alto, 270));
                }
            }
            registrarGrupo("arboles." + color, arboles);
        }

        Image rocas = GestorImagenes.cargarArchivo("Assets/Props-Rocks.png");
        List<Image> grandes = new ArrayList<>();
        List<Image> chicas = new ArrayList<>();
        for (ExtractorSprites.Region r : ExtractorSprites.buscar(rocas, 1, 30)) {
            if (r.alto >= 12 && r.ancho >= 10 && grandes.size() < 10) {
                grandes.add(escalarHasta(ExtractorSprites.recortar(rocas, r), r.alto, 110));
            } else if (r.alto >= 5 && chicas.size() < 10) {
                chicas.add(escalarHasta(ExtractorSprites.recortar(rocas, r), r.alto, 40));
            }
        }
        registrarGrupo("rocas", grandes);

        Image edificios = GestorImagenes.cargarArchivo("Assets/Buildings.png");
        List<Image> casas = new ArrayList<>();
        if (ConfigSprites.activado("usar.edificios", false)) {
            for (ExtractorSprites.Region r : ExtractorSprites.buscar(edificios, 2, 500)) {
                if (r.alto >= 24 && r.ancho <= 220 && r.alto <= 240 && casas.size() < 3) {
                    casas.add(escalarHasta(ExtractorSprites.recortar(edificios, r), r.alto, 280));
                }
            }
        }
        registrarGrupo("edificios", casas);

        // Hive.png del pack es una hoja de piezas sueltas (panales, puertas, techos),
        // no una colmena completa; por eso la colmena se dibuja en pixel art por código.
        List<Image> colmenas = new ArrayList<>();
        colmenas.add(GestorImagenes.escalar(colmenaPixelArt(), Config.ESCALA));
        registrarGrupo("colmena", colmenas);

        Image treeAssets = GestorImagenes.cargarArchivo("Assets/Tree-Assets.png");
        List<Image> deco = new ArrayList<>(chicas);
        for (ExtractorSprites.Region r : ExtractorSprites.buscar(treeAssets, 2, 25)) {
            // solo piezas compactas (arbustos, hongos); se descartan ramas y pedazos de árbol
            double relleno = r.pixeles / (double) (r.ancho * r.alto);
            double proporcion = r.ancho / (double) r.alto;
            if (r.alto >= 8 && r.alto <= 40 && r.ancho <= 48 && relleno >= 0.45
                    && proporcion >= 0.5 && proporcion <= 2.5 && deco.size() < 16) {
                deco.add(escalarHasta(ExtractorSprites.recortar(treeAssets, r), r.alto, 84));
            }
        }
        registrarGrupo("decoracion", deco);

        // ---------- Fondos y HUD ----------
        registrarFondo("fondo.menu", "Background/Background.png");
        registrarFondo("fondo.bosque", "Trees/Background.png");
        // HUD/Base-01.png es un kit de interfaz completo (botones, barras, íconos):
        // se registra, pero el HUD se dibuja con código para no pintar la hoja entera.
        Image hud = GestorImagenes.cargarArchivo("HUD/Base-01.png");
        if (hud != null) {
            GestorImagenes.registrar("hud.kit", hud);
        }

        // ---------- Tiles (Tile Map) ----------
        int t = Config.TAM_TILE_ORIGEN;
        int s = Config.ESCALA;
        Tileset bosque = Tileset.analizar(GestorImagenes.cargarArchivo("Assets/Tiles.png"), t, s);
        Tileset interior = Tileset.analizar(GestorImagenes.cargarArchivo("Assets/Interior-01.png"), t, s);
        registrarGrupo("tiles.pasto", conRespaldo(bosque.getPasto(), Color.web("#4f8f3a"), 1));
        registrarGrupo("tiles.tierra", conRespaldo(bosque.getTierra(), Color.web("#8b6b45"), 2));
        registrarGrupo("tiles.piedra", conRespaldo(bosque.getPiedra(), Color.web("#6e6a72"), 3));
        List<Image> arena = !interior.getPiedra().isEmpty() ? interior.getPiedra()
                : !interior.getDominante().isEmpty() ? interior.getDominante() : grupo("tiles.piedra");
        registrarGrupo("tiles.arena", arena);

        cargado = true;
        System.out.println("[Recursos] Imágenes en el HashMap: " + GestorImagenes.getCantidad()
                + " | archivos faltantes: " + GestorImagenes.getFaltantes().size());
    }

    /** Colmena tipo "skep" de paja, 18x20 pixeles. */
    private static Image colmenaPixelArt() {
        String[] p = {
            ".......1111.......",
            ".....11222211.....",
            "....1222222221....",
            "...133333333331...",
            "...122222222221...",
            "..13333333333331..",
            "..12222222222221..",
            ".1333333333333331.",
            ".1222222222222221.",
            ".1333334444333331.",
            "122222444444222221",
            "133333444444333331",
            "122222444444222221",
            "133333444444333331",
            "122222222222222221",
            "133333333333333331",
            "122222222222222221",
            ".1111111111111111.",
            "..55555555555555..",
            "...555555555555..."
        };
        int[] colores = {0, 0xFF5A3A12, 0xFFE8B84A, 0xFFC08A2E, 0xFF2A1A0A, 0x553A2A10};
        int w = p[0].length();
        int h = p.length;
        int[] px = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                char c = p[y].charAt(x);
                px[y * w + x] = c == '.' ? 0 : colores[c - '0'];
            }
        }
        // abejitas alrededor de la entrada
        px[8 * w + 2] = 0xFFFFD84A;
        px[6 * w + 15] = 0xFFFFD84A;
        return Pixeles.crear(px, w, h);
    }

    private static List<Image> conRespaldo(List<Image> lista, Color color, long semilla) {
        if (!lista.isEmpty()) {
            return lista;
        }
        return Tileset.generar(color, semilla, Config.TAM_TILE_ORIGEN, Config.ESCALA, 4);
    }

    /** Escala con el factor entero más grande (máx. Config.ESCALA) sin pasar de la altura máxima. */
    private static Image escalarHasta(Image img, int altoOriginal, int alturaMaxima) {
        int esc = Config.ESCALA;
        while (esc > 1 && altoOriginal * esc > alturaMaxima) {
            esc--;
        }
        return GestorImagenes.escalar(img, esc);
    }

    private static void registrarFondo(String clave, String ruta) {
        Image img = GestorImagenes.cargarArchivo(ruta);
        if (img == null) {
            return;
        }
        int f = (int) Math.max(Math.ceil(Config.ANCHO / img.getWidth()), Math.ceil(Config.ALTO / img.getHeight()));
        GestorImagenes.registrar(clave, GestorImagenes.escalar(img, Math.max(1, Math.min(f, 8))));
    }

    private static HojaSprites hoja(String clave, String ruta, int escala, int framesForzados) {
        HojaSprites h = HojaSprites.cargar(ruta, escala, framesForzados);
        registrarHoja(clave, h);
        return h;
    }

    private static void registrarHoja(String clave, HojaSprites h) {
        HOJAS.put(clave, h);
        GestorImagenes.registrar(clave, h.getImagen());
    }

    private static void registrarGrupo(String nombre, List<Image> imagenes) {
        GRUPOS.put(nombre, imagenes);
        for (int i = 0; i < imagenes.size(); i++) {
            GestorImagenes.registrar(nombre + "." + i, imagenes.get(i));
        }
        System.out.println("[Grupo] " + nombre + ": " + imagenes.size() + " imágenes");
    }

    public static HojaSprites hoja(String clave) {
        HojaSprites h = HOJAS.get(clave);
        if (h == null) {
            throw new IllegalStateException("Hoja de sprites no cargada: " + clave);
        }
        return h;
    }

    public static boolean tieneHoja(String clave) {
        return HOJAS.containsKey(clave);
    }

    public static List<Image> grupo(String nombre) {
        List<Image> l = GRUPOS.get(nombre);
        return l != null ? l : Collections.emptyList();
    }
}
