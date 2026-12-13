package jahirslegend.motor;

import java.io.IOException;
import java.util.Optional;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import jahirslegend.datos.Puntuaciones;
import jahirslegend.mundo.Mundo;
import jahirslegend.mundo.Nivel;
import jahirslegend.recursos.GestorImagenes;
import jahirslegend.ui.HUD;
import jahirslegend.ui.Pantallas;

/**
 * Controla el ciclo de juego (game loop) y los estados: menú, niveles, pausa,
 * fin del juego y tabla de puntuaciones.
 */
public class Juego {

    public enum Estado { ERROR, MENU, SELECCION_NIVEL, CONTROLES, INTRO_NIVEL, JUGANDO, PAUSA, NIVEL_COMPLETADO, FIN, PUNTUACIONES, SECRETO }

    private static final String[] OPCIONES = {"Jugar", "Seleccionar nivel", "Controles", "Mejores puntuaciones", "Salir"};

    private final Stage ventana;
    private final GraphicsContext gc;
    private final Teclado teclado;
    private final HUD hud = new HUD();
    private final Pantallas pantallas = new Pantallas();
    private final Puntuaciones puntuaciones = new Puntuaciones(Config.ARCHIVO_PUNTUACIONES);

    private AnimationTimer ciclo;
    private long ultimoTiempo;
    private Estado estado;
    private double tiempoEstado;
    private double tiempoGlobal;
    private int seleccionMenu;
    private int seleccionNivel;
    private final Nivel[] niveles = new Nivel[Config.TOTAL_NIVELES];

    private int numeroNivel;
    private Nivel nivel;
    private Mundo mundo;
    private int puntaje;
    private int vidas;
    private boolean victoria;
    private boolean nombrePedido;
    private boolean nombreResuelto;
    private int posicionResaltada = -1;
    private boolean depuracion;
    private Estado estadoAntesDelSecreto = Estado.MENU;

    public Juego(Stage ventana, Canvas canvas, Teclado teclado) {
        this.ventana = ventana;
        this.gc = canvas.getGraphicsContext2D();
        this.teclado = teclado;
        desactivarSuavizado(gc);
        for (int i = 0; i < niveles.length; i++) {
            try {
                niveles[i] = Nivel.cargar(i + 1);
            } catch (IOException | RuntimeException e) {
                GestorImagenes.getFaltantes().add("niveles/nivel" + (i + 1) + ".txt (" + e.getMessage() + ")");
            }
        }
        estado = GestorImagenes.getFaltantes().isEmpty() ? Estado.MENU : Estado.ERROR;
    }

    /** En JavaFX 12+ evita que el pixel art se vea borroso al escalar. */
    private static void desactivarSuavizado(GraphicsContext gc) {
        try {
            gc.getClass().getMethod("setImageSmoothing", boolean.class).invoke(gc, false);
        } catch (ReflectiveOperationException e) {
            // JavaFX 11: no existe; las imágenes ya vienen escaladas sin suavizado
        }
    }

    /** Inicia el ciclo principal: se ejecuta ~60 veces por segundo. */
    public void iniciar() {
        ciclo = new AnimationTimer() {
            @Override
            public void handle(long ahora) {
                if (ultimoTiempo == 0) {
                    ultimoTiempo = ahora;
                }
                double dt = Math.min(0.05, (ahora - ultimoTiempo) / 1e9);
                ultimoTiempo = ahora;
                cuadro(dt);
            }
        };
        ciclo.start();
    }

    public void detener() {
        if (ciclo != null) {
            ciclo.stop();
        }
    }

    /** Un cuadro del juego: actualizar la lógica y después dibujar. */
    public void cuadro(double dt) {
        tiempoEstado += dt;
        tiempoGlobal += dt;
        actualizar(dt);
        dibujar();
        teclado.finDeCuadro();
    }

    private void cambiarEstado(Estado nuevo) {
        estado = nuevo;
        tiempoEstado = 0;
    }

    private boolean enter() {
        return teclado.fuePresionada(KeyCode.ENTER, KeyCode.SPACE);
    }

    // ------------------------------------------------------------------ lógica

    private void actualizar(double dt) {
        // Easter egg: escribir J-A-H-I-R en el menú o durante el juego
        if ((estado == Estado.JUGANDO || estado == Estado.MENU) && teclado.consumirSecreto("JAHIR")) {
            estadoAntesDelSecreto = estado;
            cambiarEstado(Estado.SECRETO);
            return;
        }
        switch (estado) {
            case SECRETO:
                if (enter() && tiempoEstado > 1.2) {
                    teclado.limpiar();
                    if (estadoAntesDelSecreto == Estado.JUGANDO && mundo != null) {
                        mundo.getJugador().cargarSuper(jahirslegend.entidades.Jugador.SUPER_MAXIMO);
                        mundo.getJugador().ganarVida();
                        mundo.mostrarMensaje("¡Poder de Jahir! +1 vida y SUPER lleno");
                    }
                    cambiarEstado(estadoAntesDelSecreto);
                }
                break;
            case ERROR:
                if (enter()) cambiarEstado(Estado.MENU);
                if (teclado.fuePresionada(KeyCode.ESCAPE)) Platform.exit();
                break;
            case MENU:
                actualizarMenu();
                break;
            case SELECCION_NIVEL:
                actualizarSeleccionNivel();
                break;
            case CONTROLES:
                if (enter() || teclado.fuePresionada(KeyCode.ESCAPE)) cambiarEstado(Estado.MENU);
                break;
            case INTRO_NIVEL:
                if ((enter() && tiempoEstado > 0.4) || tiempoEstado > 4.5) {
                    teclado.limpiar();
                    cambiarEstado(Estado.JUGANDO);
                }
                break;
            case JUGANDO:
                actualizarJugando(dt);
                break;
            case PAUSA:
                if (teclado.fuePresionada(KeyCode.P, KeyCode.ESCAPE)) cambiarEstado(Estado.JUGANDO);
                if (teclado.fuePresionada(KeyCode.Q)) cambiarEstado(Estado.MENU);
                break;
            case NIVEL_COMPLETADO:
                if (enter() && tiempoEstado > 1.0) {
                    cargarNivel(numeroNivel + 1);
                }
                break;
            case FIN:
                actualizarFin();
                break;
            case PUNTUACIONES:
            default:
                if (enter() || teclado.fuePresionada(KeyCode.ESCAPE)) cambiarEstado(Estado.MENU);
                break;
        }
    }

    private void actualizarMenu() {
        if (teclado.fuePresionada(KeyCode.UP, KeyCode.W)) {
            seleccionMenu = (seleccionMenu + OPCIONES.length - 1) % OPCIONES.length;
        }
        if (teclado.fuePresionada(KeyCode.DOWN, KeyCode.S)) {
            seleccionMenu = (seleccionMenu + 1) % OPCIONES.length;
        }
        if (teclado.fuePresionada(KeyCode.ENTER)) {
            switch (seleccionMenu) {
                case 0: nuevaPartida(1); break;
                case 1: cambiarEstado(Estado.SELECCION_NIVEL); break;
                case 2: cambiarEstado(Estado.CONTROLES); break;
                case 3: posicionResaltada = -1; cambiarEstado(Estado.PUNTUACIONES); break;
                default: Platform.exit();
            }
        }
    }

    private void actualizarSeleccionNivel() {
        if (teclado.fuePresionada(KeyCode.UP, KeyCode.W)) {
            seleccionNivel = (seleccionNivel + niveles.length - 1) % niveles.length;
        }
        if (teclado.fuePresionada(KeyCode.DOWN, KeyCode.S)) {
            seleccionNivel = (seleccionNivel + 1) % niveles.length;
        }
        if (teclado.fuePresionada(KeyCode.ENTER)) {
            nuevaPartida(seleccionNivel + 1);
        } else if (teclado.fuePresionada(KeyCode.ESCAPE, KeyCode.BACK_SPACE)) {
            cambiarEstado(Estado.MENU);
        }
    }

    private void actualizarJugando(double dt) {
        if (teclado.fuePresionada(KeyCode.P, KeyCode.ESCAPE)) {
            cambiarEstado(Estado.PAUSA);
            return;
        }
        if (teclado.fuePresionada(KeyCode.F3)) {
            depuracion = !depuracion;
            mundo.setDepuracion(depuracion);
        }
        if (Config.DEBUG && teclado.fuePresionada(KeyCode.N)) {
            mundo.depurarSaltarAlFinal();
        }
        mundo.actualizar(dt);
        if (mundo.listoParaSalir()) {
            puntaje = mundo.getPuntaje();
            vidas = mundo.getJugador().getVida();
            if (numeroNivel >= Config.TOTAL_NIVELES) {
                terminarPartida(true);
            } else {
                cambiarEstado(Estado.NIVEL_COMPLETADO);
            }
        } else if (mundo.derrota()) {
            puntaje = mundo.getPuntaje();
            terminarPartida(false);
        }
    }

    private void actualizarFin() {
        if (!nombrePedido && tiempoEstado > 1.2) {
            nombrePedido = true;
            if (puntuaciones.califica(puntaje)) {
                String auto = System.getProperty("jahir.nombreAuto");
                if (auto != null) {
                    posicionResaltada = puntuaciones.agregar(auto, puntaje);
                    nombreResuelto = true;
                } else {
                    Platform.runLater(this::pedirNombre);
                }
            } else {
                nombreResuelto = true;
            }
        }
        if (nombreResuelto && enter()) {
            cambiarEstado(Estado.PUNTUACIONES);
        }
    }

    /** Cuadro de diálogo para el nombre del jugador cuando entra al top 10. */
    private void pedirNombre() {
        TextInputDialog dialogo = new TextInputDialog("Jahir");
        dialogo.initOwner(ventana);
        dialogo.setTitle("¡Nuevo récord!");
        dialogo.setHeaderText("¡Entraste al top 10 con " + puntaje + " puntos!");
        dialogo.setContentText("Escribe tu nombre:");
        Optional<String> respuesta = dialogo.showAndWait();
        posicionResaltada = puntuaciones.agregar(respuesta.orElse("Anónimo"), puntaje);
        teclado.limpiar();
        nombreResuelto = true;
    }

    private void nuevaPartida(int nivelInicial) {
        puntaje = 0;
        vidas = Config.VIDAS_INICIALES;
        cargarNivel(nivelInicial);
    }

    private void cargarNivel(int numero) {
        numeroNivel = numero;
        try {
            nivel = Nivel.cargar(numero);
        } catch (IOException | RuntimeException e) {
            GestorImagenes.getFaltantes().add("niveles/nivel" + numero + ".txt (" + e.getMessage() + ")");
            cambiarEstado(Estado.ERROR);
            return;
        }
        mundo = new Mundo(nivel, teclado, puntaje, vidas);
        mundo.setDepuracion(depuracion);
        cambiarEstado(Estado.INTRO_NIVEL);
    }

    private void terminarPartida(boolean gano) {
        victoria = gano;
        nombrePedido = false;
        nombreResuelto = false;
        posicionResaltada = -1;
        cambiarEstado(Estado.FIN);
    }

    // ------------------------------------------------------------------ dibujo

    private void dibujar() {
        switch (estado) {
            case ERROR:
                pantallas.error(gc, GestorImagenes.getFaltantes());
                break;
            case MENU:
                pantallas.menu(gc, tiempoGlobal, OPCIONES, seleccionMenu);
                break;
            case SELECCION_NIVEL:
                pantallas.seleccionNivel(gc, niveles, seleccionNivel, tiempoGlobal);
                break;
            case CONTROLES:
                pantallas.controles(gc, tiempoGlobal);
                break;
            case INTRO_NIVEL:
                pantallas.introNivel(gc, nivel, tiempoEstado);
                break;
            case JUGANDO:
                mundo.dibujar(gc);
                hud.dibujar(gc, mundo);
                dibujarMira();
                break;
            case SECRETO:
                if (estadoAntesDelSecreto == Estado.JUGANDO && mundo != null) {
                    mundo.dibujar(gc);
                } else {
                    pantallas.menu(gc, tiempoGlobal, OPCIONES, seleccionMenu);
                }
                pantallas.secreto(gc, tiempoEstado);
                break;
            case PAUSA:
                mundo.dibujar(gc);
                hud.dibujar(gc, mundo);
                pantallas.pausa(gc);
                break;
            case NIVEL_COMPLETADO:
                pantallas.nivelCompletado(gc, numeroNivel, puntaje, tiempoEstado);
                break;
            case FIN:
                pantallas.finDelJuego(gc, victoria, puntaje, tiempoEstado, nombreResuelto);
                break;
            case PUNTUACIONES:
            default:
                pantallas.puntuaciones(gc, puntuaciones.getRegistros(), posicionResaltada, tiempoGlobal);
                break;
        }
    }

    /** Mira del mouse (solo si el mouse se está usando). */
    private void dibujarMira() {
        if (!teclado.ratonActivo()) {
            return;
        }
        double x = teclado.getRatonX();
        double y = teclado.getRatonY();
        gc.setStroke(javafx.scene.paint.Color.rgb(255, 245, 210, 0.9));
        gc.setLineWidth(2);
        gc.strokeOval(x - 10, y - 10, 20, 20);
        gc.strokeLine(x - 16, y, x - 6, y);
        gc.strokeLine(x + 6, y, x + 16, y);
        gc.strokeLine(x, y - 16, x, y - 6);
        gc.strokeLine(x, y + 6, x, y + 16);
    }

    // ------------------------------------------------------------------ acceso para pruebas

    public Estado getEstado() {
        return estado;
    }

    public Mundo getMundo() {
        return mundo;
    }

    public int getNumeroNivel() {
        return numeroNivel;
    }

    public int getPuntaje() {
        return puntaje;
    }
}
