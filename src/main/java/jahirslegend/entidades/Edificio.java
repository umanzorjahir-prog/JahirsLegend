package jahirslegend.entidades;

import javafx.scene.image.Image;

/** Casa del pueblo de Altobosque: bloquea por sus cimientos. */
public class Edificio extends Obstaculo {

    public Edificio(Image imagen, double centroX, double baseY) {
        super(imagen, centroX, baseY, 0.86, 0.42);
    }
}
