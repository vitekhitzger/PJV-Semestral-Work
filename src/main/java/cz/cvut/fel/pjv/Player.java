package cz.cvut.fel.pjv;
import javafx.scene.image.Image;

import java.util.ArrayList;

public class Player extends Entity {

    public Player(double coordinateX, double coordinateY, double width, double height, boolean visible, int id, Image image, ArrayList<Item> items) {
        super(coordinateX, coordinateY, width, height, visible, id, image);
    }
}
