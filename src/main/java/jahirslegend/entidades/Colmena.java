package jahirslegend.entidades;

import javafx.scene.image.Image;

/** Colmena: obstáculo del que el Rey Jabalí invoca abejas. */
public class Colmena extends Obstaculo {

    public Colmena(Image imagen, double centroX, double baseY) {
        super(imagen, centroX, baseY, 0.60, 0.50);
    }
}
