package jahirslegend.entidades;

import javafx.scene.image.Image;

/** Árbol del bosque: solo el tronco bloquea el paso. */
public class Arbol extends Obstaculo {

    public Arbol(Image imagen, double centroX, double baseY) {
        super(imagen, centroX, baseY, 0.30, 0.20);
    }
}
