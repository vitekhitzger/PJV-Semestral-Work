package cz.cvut.fel.pjv.Model;
import cz.cvut.fel.pjv.Interactive;
import javafx.scene.image.Image;

public class Entity extends GameObject implements Interactive {

    public Entity(double coordinateX, double coordinateY, double width, double height) {
        super(coordinateX, coordinateY, width, height);
    }
}
