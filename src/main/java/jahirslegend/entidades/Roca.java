package jahirslegend.entidades;

import javafx.scene.image.Image;

/** Roca: casi toda la imagen es sólida. */
public class Roca extends Obstaculo {

    public Roca(Image imagen, double centroX, double baseY) {
        super(imagen, centroX, baseY, 0.80, 0.60);
    }
}
