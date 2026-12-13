package jahirslegend.entidades;

import java.util.HashSet;
import java.util.Set;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import jahirslegend.motor.Camara;
import jahirslegend.mundo.Mundo;

/**
 * SUPER de Jahir, la "Furia del Bosque": una onda de energía que crece desde el
 * héroe y golpea a todos los enemigos que alcanza (incluso a los caracoles
 * escondidos en su concha).
 */
public class OndaSuper extends ObjetoJuego {

    private static final double VELOCIDAD = 950;
    private static final double RADIO_MAXIMO = 640;
    private static final int DANIO = 3;
    private static final int DANIO_JEFE = 6;

    private double radio;
    private final Set<Enemigo> golpeados = new HashSet<>();

    public OndaSuper(double centroX, double centroY) {
        super(centroX - 1, centroY - 1, 2, 2);
    }

    @Override
    public void actualizar(double dt, Mundo mundo) {
        radio += VELOCIDAD * dt;
        for (Enemigo e : mundo.getEnemigos()) {
            if (!e.puedeDaniar() || golpeados.contains(e)) {
                continue;
            }
            double d = Math.hypot(e.getCentroX() - getCentroX(), e.getCentroY() - getCentroY());
            if (d < radio + e.getAncho() / 2) {
                golpeados.add(e);
                e.alSerGolpeadoPorSuper();
                e.recibirDanio(e instanceof JefeJabali ? DANIO_JEFE : DANIO);
                if (d > 1) {
                    e.empujar((e.getCentroX() - getCentroX()) / d * 40, (e.getCentroY() - getCentroY()) / d * 40, mundo);
                }
                mundo.registrarGolpe(e.getCentroX(), e.getCentroY());
                if (e.reclamarRecompensa()) {
                    mundo.notificarDerrota(e);
                }
            }
        }
        if (radio > RADIO_MAXIMO) {
            desactivar();
        }
    }

    @Override
    public void dibujar(GraphicsContext gc, Camara camara) {
        double cx = camara.aPantallaX(getCentroX());
        double cy = camara.aPantallaY(getCentroY());
        double p = radio / RADIO_MAXIMO;
        double a = Math.max(0, 1 - p);
        gc.setFill(Color.rgb(140, 255, 170, 0.12 * a));
        gc.fillOval(cx - radio, cy - radio, radio * 2, radio * 2);
        gc.setLineWidth(18 * a + 2);
        gc.setStroke(Color.rgb(120, 255, 160, 0.55 * a));
        gc.strokeOval(cx - radio, cy - radio, radio * 2, radio * 2);
        double r2 = radio * 0.82;
        gc.setLineWidth(8 * a + 1);
        gc.setStroke(Color.rgb(255, 225, 110, 0.8 * a));
        gc.strokeOval(cx - r2, cy - r2, r2 * 2, r2 * 2);
        gc.setFill(Color.rgb(255, 245, 190, 0.9 * a));
        for (int i = 0; i < 16; i++) {
            double ang = i * Math.PI / 8 + p * 2;
            gc.fillRect(cx + Math.cos(ang) * radio - 3, cy + Math.sin(ang) * radio - 3, 6, 6);
        }
    }

    @Override
    public double getProfundidad() {
        return y + 5000;
    }
}
