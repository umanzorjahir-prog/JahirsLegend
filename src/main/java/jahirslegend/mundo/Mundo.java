package jahirslegend.mundo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import jahirslegend.entidades.Abeja;
import jahirslegend.entidades.Arbol;
import jahirslegend.entidades.Caracol;
import jahirslegend.entidades.Colmena;
import jahirslegend.entidades.Enemigo;
import jahirslegend.entidades.Item;
import jahirslegend.entidades.ItemCorazon;
import jahirslegend.entidades.ItemGema;
import jahirslegend.entidades.ItemPoder;
import jahirslegend.entidades.Jabali;
import jahirslegend.entidades.JefeJabali;
import jahirslegend.entidades.Jugador;
import jahirslegend.entidades.ObjetoJuego;
import jahirslegend.entidades.Obstaculo;
import jahirslegend.entidades.Particula;
import jahirslegend.entidades.Portal;
import jahirslegend.entidades.OndaSuper;
import jahirslegend.entidades.Proyectil;
import jahirslegend.entidades.TextoFlotante;
import jahirslegend.motor.Camara;
import jahirslegend.motor.Config;
import jahirslegend.motor.Teclado;
import jahirslegend.recursos.GestorImagenes;
import jahirslegend.recursos.Recursos;

/**
 * Un nivel en juego: el tile map, la cámara y la colección (ArrayList) con
 * TODOS los objetos del juego, que se recorren uno por uno en cada ciclo.
 */
public class Mundo {

    private final Nivel nivel;
    private final Teclado teclado;
    private final TileMap mapa;
    private final Camara camara;
    private final Jugador jugador;
    private final GeneradorObstaculos generador;
    private final Random azar;

    /** Colección principal de personajes y objetos del juego. */
    private final ArrayList<ObjetoJuego> objetos = new ArrayList<>();
    /** Objetos creados durante el ciclo; se agregan al final para no modificar la lista mientras se recorre. */
    private final ArrayList<ObjetoJuego> nuevos = new ArrayList<>();
    private final ArrayList<ObjetoJuego> ordenados = new ArrayList<>();
    private final ArrayList<Particula> particulas = new ArrayList<>();
    private final ArrayList<Obstaculo> colmenas = new ArrayList<>();

    private int indiceEvento;
    private int puntaje;
    private int filaRecord;
    private int enemigosDerrotados;
    private JefeJabali jefe;
    private Portal portal;
    private boolean completado;
    private double tiempoCompletado;
    private String mensaje = "";
    private double tiempoMensaje;
    private double tiempoAnuncioJefe;
    private boolean depuracion;

    // ---- sensación de impacto ("game feel")
    private final ArrayList<TextoFlotante> textos = new ArrayList<>();
    private int combo;
    private double tiempoCombo;
    private double pulsoCombo;
    private double congelado;
    private double lento;
    private double flashBlanco;
    private double flashRojo;
    private final Tutorial tutorial;

    public Mundo(Nivel nivel, Teclado teclado, int puntajeInicial, int vidas) {
        this.nivel = nivel;
        this.teclado = teclado;
        this.puntaje = puntajeInicial;
        this.azar = new Random(nivel.getSemilla() * 31 + 7);
        this.mapa = TileMap.generar(nivel);
        this.tutorial = nivel.tieneTutorial() ? new Tutorial() : null;
        double altoMundo = mapa.getAltoMundo();
        int t = Config.TILE;
        this.camara = new Camara(altoMundo - Config.ALTO, 0);

        int filaInicio = mapa.getFilas() - 1;
        double xInicio = mapa.getCentroCamino(filaInicio) * t + t / 2.0;
        jugador = new Jugador(xInicio, altoMundo - t * 1.2);
        jugador.setVida(vidas);
        objetos.add(jugador);
        filaRecord = mapa.filaDeY(jugador.getY());

        if (nivel.esNivelJefe()) {
            prepararArena();
        } else {
            portal = new Portal(Config.ANCHO / 2.0, t * 2.2);
            objetos.add(portal);
            List<Image> dorados = Recursos.grupo("arboles.Golden");
            if (!dorados.isEmpty()) {
                objetos.add(new Arbol(dorados.get(0), t * 3.2, t * 3.6));
                objetos.add(new Arbol(dorados.get(0), Config.ANCHO - t * 3.2, t * 3.6));
            }
        }
        generador = new GeneradorObstaculos(nivel, mapa);
        generador.iniciar(altoMundo - 5 * t);
        generador.actualizar(this, camara);
        objetos.addAll(nuevos);
        nuevos.clear();
        mostrarMensaje(nivel.getNombre());
    }

    /** El último nivel termina en la guarida del jefe, rodeada de colmenas. */
    private void prepararArena() {
        int t = Config.TILE;
        List<Image> img = Recursos.grupo("colmena");
        Image colmena = img.isEmpty() ? GestorImagenes.marcador(48, 48) : img.get(0);
        double[][] pos = {{1.5, 4.0}, {Config.COLUMNAS - 1.5, 4.0}, {1.5, 11.5}, {Config.COLUMNAS - 1.5, 11.5}};
        for (double[] p : pos) {
            Colmena c = new Colmena(colmena, p[0] * t, p[1] * t);
            objetos.add(c);
            colmenas.add(c);
        }
    }

    // ------------------------------------------------------------------ ciclo

    public void actualizar(double dtReal) {
        flashBlanco = Math.max(0, flashBlanco - dtReal);
        flashRojo = Math.max(0, flashRojo - dtReal);
        pulsoCombo = Math.max(0, pulsoCombo - dtReal);
        // "hit-stop": el juego se congela un instante al acertar un golpe fuerte
        if (congelado > 0) {
            congelado -= dtReal;
            camara.actualizar(dtReal);
            return;
        }
        // cámara lenta durante el SUPER
        double dt = lento > 0 ? dtReal * 0.35 : dtReal;
        lento -= dtReal;
        tiempoCombo -= dt;
        if (tiempoCombo <= 0) {
            combo = 0;
        }
        // 1. se actualiza cada objeto de la colección (el jugador va primero)
        for (int i = 0; i < objetos.size(); i++) {
            ObjetoJuego o = objetos.get(i);
            if (o.isActivo()) {
                o.actualizar(dt, this);
            }
        }
        // 2. el escenario avanza según la posición del jugador
        if (jugador.estaVivo()) {
            camara.seguir(jugador.getY());
        }
        camara.actualizar(dt);
        // 3. enemigos planificados y obstáculos aleatorios
        procesarEventos();
        generador.actualizar(this, camara);
        // 4. colisiones
        revisarColisiones();
        // 5. limpieza de la colección
        objetos.removeIf(this::debeEliminarse);
        objetos.addAll(nuevos);
        nuevos.clear();

        for (Particula p : particulas) {
            p.actualizar(dt);
        }
        particulas.removeIf(p -> !p.viva());
        for (TextoFlotante t : textos) {
            t.actualizar(dt);
        }
        textos.removeIf(t -> !t.vivo());
        if (tutorial != null) {
            tutorial.actualizar(dt, this);
        }

        int fila = mapa.filaDeY(jugador.getY());
        if (fila < filaRecord) {
            puntaje += 10 * (filaRecord - fila);
            filaRecord = fila;
        }
        tiempoMensaje -= dt;
        tiempoAnuncioJefe -= dt;
        revisarFinDeNivel(dt);
    }

    private void procesarEventos() {
        List<Nivel.Evento> eventos = nivel.getEventos();
        while (indiceEvento < eventos.size()) {
            Nivel.Evento e = eventos.get(indiceEvento);
            int filaMapa = Math.max(0, mapa.getFilas() - 1 - e.fila);
            double yFila = filaMapa * (double) Config.TILE;
            if (yFila + Config.TILE < camara.getY() - Config.TILE * 0.5) {
                break; // todavía no llegamos a esa fila
            }
            crearDesdeEvento(e, filaMapa);
            indiceEvento++;
        }
    }

    private void crearDesdeEvento(Nivel.Evento e, int filaMapa) {
        int t = Config.TILE;
        double cx = Math.max(0, Math.min(Config.COLUMNAS - 1, e.columna)) * t + t / 2.0;
        double pie = filaMapa * t + t;
        switch (e.tipo) {
            case "JABALI": colocar(new Jabali(cx, pie), filaMapa); break;
            case "ABEJA": agregar(new Abeja(cx, pie)); break;
            case "CARACOL": colocar(new Caracol(cx, pie), filaMapa); break;
            case "CORAZON": colocar(new ItemCorazon(cx, pie - t / 2.0), filaMapa); break;
            case "GEMA": colocar(new ItemGema(cx, pie - t / 2.0), filaMapa); break;
            case "PODER": colocar(new ItemPoder(cx, pie - t / 2.0), filaMapa); break;
            case "JEFE":
                jefe = new JefeJabali(Config.ANCHO / 2.0, 6.5 * t);
                agregar(jefe);
                break;
            default:
                System.err.println("[Nivel] Tipo de evento desconocido: " + e.tipo);
        }
    }

    /** Si el punto planificado cae sobre un obstáculo, se mueve al centro del sendero. */
    private void colocar(ObjetoJuego o, int filaMapa) {
        if (obstaculoEn(o.getLimites()) != null) {
            double cx = mapa.getCentroCamino(filaMapa) * Config.TILE + Config.TILE / 2.0;
            o.setPosicion(cx - o.getAncho() / 2, o.getY());
        }
        agregar(o);
    }

    private void revisarColisiones() {
        for (ObjetoJuego o : objetos) {
            if (!(o instanceof Proyectil) || !o.isActivo()) {
                continue;
            }
            Proyectil p = (Proyectil) o;
            if (p.esDelJugador()) {
                for (ObjetoJuego otro : objetos) {
                    if (otro instanceof Enemigo && p.colisionaCon(otro)) {
                        Enemigo e = (Enemigo) otro;
                        if (!e.puedeDaniar()) {
                            continue;
                        }
                        p.desactivar();
                        if (e.bloqueaProyectil()) {
                            chispas(p.getCentroX(), p.getCentroY(), Color.LIGHTGRAY, 6);
                        } else {
                            e.recibirDanio(p.getDanio());
                            double v = Math.max(1, Math.hypot(p.getVx(), p.getVy()));
                            e.empujar(p.getVx() / v * 14, p.getVy() / v * 14, this);
                            chispas(p.getCentroX(), p.getCentroY(), Color.rgb(180, 255, 200), 8);
                            registrarGolpe(e.getCentroX(), e.getY());
                            if (e.reclamarRecompensa()) {
                                notificarDerrota(e);
                            }
                        }
                        break;
                    }
                }
                if (p.isActivo() && obstaculoEn(p.getLimites()) != null) {
                    p.desactivar();
                    chispas(p.getCentroX(), p.getCentroY(), Color.rgb(140, 200, 110), 5);
                }
            } else if (jugador.estaVivo() && p.colisionaCon(jugador)) {
                p.desactivar();
                if (!jugador.isInvulnerable()) {
                    jugador.recibirDanio();
                    alRecibirGolpe();
                }
            }
        }
        for (ObjetoJuego o : objetos) {
            if (o instanceof Enemigo && ((Enemigo) o).puedeDaniar() && o.colisionaCon(jugador)
                    && jugador.estaVivo() && !jugador.isInvulnerable()) {
                jugador.recibirDanio();
                alRecibirGolpe();
            } else if (o instanceof Item && o.isActivo() && o.colisionaCon(jugador) && jugador.estaVivo()) {
                ((Item) o).aplicar(jugador, this);
                o.desactivar();
                textos.add(new TextoFlotante(o.getCentroX(), o.getY(), getMensaje(), Color.rgb(255, 240, 150), 16));
                tiempoMensaje = 0;
                chispas(o.getCentroX(), o.getCentroY(), Color.rgb(255, 240, 150), 12);
            }
        }
    }

    private void alRecibirGolpe() {
        camara.sacudir(10);
        flashRojo = 0.3;
        combo = 0;
        chispas(jugador.getCentroX(), jugador.getCentroY(), Color.rgb(255, 90, 90), 12);
        if (!jugador.estaVivo()) {
            mostrarMensaje("Jahir ha caído...");
        }
    }

    /** Llamado por el jugador al chocar con un obstáculo. */
    public void alChocarObstaculo(Jugador j, Obstaculo o) {
        alRecibirGolpe();
        if (j.estaVivo()) {
            mostrarMensaje("¡Cuidado con los obstáculos!");
        }
    }

    /** Un enemigo llegó a 0 de vida: puntos (multiplicados por el combo), efectos y premios. */
    public void notificarDerrota(Enemigo e) {
        enemigosDerrotados++;
        double multiplicador = 1 + Math.min(combo, 10) * 0.1;
        int puntos = (int) Math.round(e.getPuntos() * multiplicador);
        sumarPuntos(puntos);
        jugador.cargarSuper(5);
        chispas(e.getCentroX(), e.getCentroY(), Color.rgb(255, 230, 120), 18);
        textos.add(new TextoFlotante(e.getCentroX(), e.getY() - 10, "+" + puntos,
                multiplicador > 1 ? Color.rgb(255, 200, 80) : Color.WHITE, 20));
        congelado = Math.max(congelado, 0.05);
        camara.sacudir(5);
        if (e == jefe) {
            camara.sacudir(24);
            congelado = 0.35;
            lento = 1.5;
            flashBlanco = 0.6;
            mostrarMensaje("¡El Rey Jabalí Sombrío ha caído!");
            return;
        }
        double r = azar.nextDouble();
        if (enemigosDerrotados % 6 == 0) {
            agregar(new ItemGema(e.getCentroX(), e.getCentroY()));
        } else if (r < 0.14 && jugador.getVida() < jugador.getVidaMaxima()) {
            agregar(new ItemCorazon(e.getCentroX(), e.getCentroY()));
        } else if (r < 0.20) {
            agregar(new ItemPoder(e.getCentroX(), e.getCentroY()));
        }
    }

    /** Elimina de la colección lo inactivo y lo que ya salió por completo de la pantalla. */
    private boolean debeEliminarse(ObjetoJuego o) {
        if (!o.isActivo()) {
            return true;
        }
        if (o == jugador || o instanceof Enemigo || o instanceof Portal) {
            return false;
        }
        double tope = o instanceof Obstaculo ? ((Obstaculo) o).getLimitesImagen().getMinY() : o.getY();
        return tope > camara.getAbajo() + 10;
    }

    private void revisarFinDeNivel(double dt) {
        if (!completado && jugador.estaVivo()) {
            if (portal != null && jugador.colisionaCon(portal)) {
                completado = true;
                sumarPuntos(1000);
                mostrarMensaje("¡Nivel completado! +1000");
            } else if (jefe != null && !jefe.isActivo()) {
                completado = true;
            }
            if (completado) {
                jugador.celebrar();
            }
        }
        if (completado) {
            tiempoCompletado += dt;
        }
    }

    // ------------------------------------------------------------------ dibujo

    public void dibujar(GraphicsContext gc) {
        mapa.dibujar(gc, camara);
        ordenados.clear();
        ordenados.addAll(objetos);
        ordenados.sort(Comparator.comparingDouble(ObjetoJuego::getProfundidad));
        for (ObjetoJuego o : ordenados) {
            Rectangle2D r = o instanceof Obstaculo ? ((Obstaculo) o).getLimitesImagen() : o.getLimites();
            if (camara.esVisible(r, 120)) {
                o.dibujar(gc, camara);
            }
        }
        for (Particula p : particulas) {
            p.dibujar(gc, camara);
        }
        for (TextoFlotante t : textos) {
            t.dibujar(gc, camara);
        }
        if (nivel.getTinte().getOpacity() > 0) {
            gc.setFill(nivel.getTinte());
            gc.fillRect(0, 0, Config.ANCHO, Config.ALTO);
        }
        if (nivel.getOscuridad() > 0) {
            double o = nivel.getOscuridad();
            RadialGradient luz = new RadialGradient(0, 0,
                    camara.aPantallaX(jugador.getCentroX()), camara.aPantallaY(jugador.getCentroY()),
                    380, false, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.rgb(10, 0, 25, 0)),
                    new Stop(0.5, Color.rgb(10, 0, 25, o * 0.45)),
                    new Stop(1, Color.rgb(10, 0, 25, o)));
            gc.setFill(luz);
            gc.fillRect(0, 0, Config.ANCHO, Config.ALTO);
        }
        if (flashBlanco > 0) {
            gc.setFill(Color.rgb(255, 255, 230, Math.min(0.7, flashBlanco)));
            gc.fillRect(0, 0, Config.ANCHO, Config.ALTO);
        }
        if (flashRojo > 0 || (jugador.estaVivo() && jugador.getVida() == 1)) {
            double a = Math.max(flashRojo * 1.5, jugador.getVida() == 1 ? 0.18 + 0.12 * Math.sin(System.nanoTime() / 1.6e8) : 0);
            RadialGradient rojo = new RadialGradient(0, 0, Config.ANCHO / 2.0, Config.ALTO / 2.0, 520, false,
                    CycleMethod.NO_CYCLE, new Stop(0.55, Color.rgb(200, 0, 30, 0)), new Stop(1, Color.rgb(200, 0, 30, Math.min(0.6, a))));
            gc.setFill(rojo);
            gc.fillRect(0, 0, Config.ANCHO, Config.ALTO);
        }
        if (depuracion) {
            for (ObjetoJuego o : objetos) {
                o.dibujarDepuracion(gc, camara);
            }
            gc.setFill(Color.YELLOW);
            gc.fillText("objetos=" + objetos.size() + "  camaraY=" + (int) camara.getY()
                    + "  fila=" + mapa.filaDeY(jugador.getY()), 10, Config.ALTO - 10);
        }
    }

    // ------------------------------------------------------------------ servicios para las entidades

    /** Cada golpe acertado suma al combo y carga la barra SUPER. */
    public void registrarGolpe(double x, double y) {
        combo++;
        tiempoCombo = 2.5;
        pulsoCombo = 0.2;
        jugador.cargarSuper(7);
    }

    /** SUPER de Jahir: onda expansiva, destello, cámara lenta y limpia los disparos enemigos. */
    public void superAtaque(Jugador j) {
        agregar(new OndaSuper(j.getCentroX(), j.getCentroY()));
        flashBlanco = 0.35;
        lento = 0.7;
        camara.sacudir(18);
        chispas(j.getCentroX(), j.getCentroY(), Color.rgb(140, 255, 170), 30);
        chispas(j.getCentroX(), j.getCentroY(), Color.rgb(255, 225, 110), 20);
        for (ObjetoJuego o : objetos) {
            if (o instanceof Proyectil && !((Proyectil) o).esDelJugador() && o.isActivo()) {
                o.desactivar();
                chispas(o.getCentroX(), o.getCentroY(), Color.rgb(200, 150, 255), 5);
            }
        }
        mostrarMensaje("¡FURIA DEL BOSQUE!");
    }

    public List<Enemigo> getEnemigos() {
        List<Enemigo> lista = new ArrayList<>();
        for (ObjetoJuego o : objetos) {
            if (o instanceof Enemigo && o.isActivo()) {
                lista.add((Enemigo) o);
            }
        }
        return lista;
    }

    public Tutorial getTutorial() { return tutorial; }
    public int getCombo() { return combo; }
    public double getPulsoCombo() { return pulsoCombo; }

    public void agregar(ObjetoJuego o) {
        nuevos.add(o);
    }

    /** Devuelve el obstáculo que toca el rectángulo, o null. */
    public Obstaculo obstaculoEn(Rectangle2D r) {
        for (ObjetoJuego o : objetos) {
            if (o instanceof Obstaculo && o.isActivo() && o.getLimites().intersects(r)) {
                return (Obstaculo) o;
            }
        }
        for (ObjetoJuego o : nuevos) {
            if (o instanceof Obstaculo && o.getLimites().intersects(r)) {
                return (Obstaculo) o;
            }
        }
        return null;
    }

    public boolean hayProyectilDelJugadorCerca(double cx, double cy, double radio) {
        for (ObjetoJuego o : objetos) {
            if (o instanceof Proyectil && o.isActivo() && ((Proyectil) o).esDelJugador()
                    && Math.hypot(o.getCentroX() - cx, o.getCentroY() - cy) < radio) {
                return true;
            }
        }
        return false;
    }

    public int contarAbejas() {
        int n = 0;
        for (ObjetoJuego o : objetos) {
            if (o instanceof Abeja && ((Abeja) o).puedeDaniar()) {
                n++;
            }
        }
        return n;
    }

    public void chispas(double x, double y, Color color, int cantidad) {
        for (int i = 0; i < cantidad; i++) {
            particulas.add(new Particula(x, y, color));
        }
    }

    public void sumarPuntos(int puntos) {
        puntaje += puntos;
    }

    public void mostrarMensaje(String texto) {
        mensaje = texto;
        tiempoMensaje = 2.2;
    }

    public void anunciarJefe() {
        tiempoAnuncioJefe = 2.6;
    }

    public List<Obstaculo> getColmenas() {
        return colmenas;
    }

    public Teclado getTeclado() { return teclado; }
    public Camara getCamara() { return camara; }
    public Jugador getJugador() { return jugador; }
    public Nivel getNivel() { return nivel; }
    public TileMap getMapa() { return mapa; }
    public int getPuntaje() { return puntaje; }
    public JefeJabali getJefe() { return jefe; }
    public String getMensaje() { return tiempoMensaje > 0 ? mensaje : ""; }
    public double getTiempoMensaje() { return tiempoMensaje; }
    public double getTiempoAnuncioJefe() { return tiempoAnuncioJefe; }
    public int getCantidadObjetos() { return objetos.size(); }
    public void setDepuracion(boolean d) { depuracion = d; }
    public boolean isDepuracion() { return depuracion; }

    /** true cuando Jahir cruzó el portal (o venció al jefe) y terminó la celebración. */
    public boolean listoParaSalir() {
        return completado && tiempoCompletado > 2.0;
    }

    public boolean derrota() {
        return jugador.derrotaTerminada();
    }

    /** Para pruebas: lleva al jugador a la salida. */
    public void depurarSaltarAlFinal() {
        completado = true;
        jugador.celebrar();
    }
}
