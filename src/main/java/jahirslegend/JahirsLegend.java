package jahirslegend;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import jahirslegend.motor.Config;
import jahirslegend.motor.Juego;
import jahirslegend.motor.Teclado;
import jahirslegend.recursos.Recursos;
import jahirslegend.ui.Texto;

/**
 * Jahir's Legend - videojuego 2D de scroll vertical en JavaFX.
 * Proyecto de Programación Orientada a Objetos.
 */
public class JahirsLegend extends Application {

    private Juego juego;

    @Override
    public void start(Stage ventana) {
        Canvas canvas = new Canvas(Config.ANCHO, Config.ALTO);
        StackPane raiz = new StackPane(canvas);
        raiz.setStyle("-fx-background-color: black;");
        Scene escena = new Scene(raiz, Config.ANCHO, Config.ALTO);
        ventana.setScene(escena);
        ventana.setTitle(Config.TITULO);
        ventana.setResizable(false);
        escena.setCursor(javafx.scene.Cursor.CROSSHAIR);

        Teclado teclado = new Teclado();
        teclado.conectar(escena);

        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.rgb(12, 18, 14));
        gc.fillRect(0, 0, Config.ANCHO, Config.ALTO);
        Texto.centrado(gc, "Cargando el bosque...", Config.ANCHO / 2.0, Config.ALTO / 2.0, 26, Color.rgb(255, 214, 110));
        ventana.show();

        // La carga de imágenes se hace una sola vez, en la fase inicial.
        Platform.runLater(() -> {
            Recursos.cargarTodo();
            juego = new Juego(ventana, canvas, teclado);
            juego.iniciar();
        });
    }

    @Override
    public void stop() {
        if (juego != null) {
            juego.detener();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
