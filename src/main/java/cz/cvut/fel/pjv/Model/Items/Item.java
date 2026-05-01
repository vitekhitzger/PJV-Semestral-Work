package cz.cvut.fel.pjv.Model.Items;

import cz.cvut.fel.pjv.Model.GameObject;
import javafx.scene.image.Image;

public abstract class Item extends GameObject {
    public Item(double x, double y, double width, double height) {
        super(x, y, width, height);
    }
}
