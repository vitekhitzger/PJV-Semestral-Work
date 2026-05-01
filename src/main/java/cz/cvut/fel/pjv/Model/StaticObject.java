package cz.cvut.fel.pjv.Model;

import cz.cvut.fel.pjv.Interactive;
import javafx.scene.image.Image;

public class StaticObject extends GameObject implements Interactive {

    public StaticObject(double coordinateX, double coordinateY, double width, double height) {
        super(coordinateX, coordinateY, width, height);
    }
}
