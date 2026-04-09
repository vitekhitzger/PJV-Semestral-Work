package cz.cvut.fel.pjv;

import javafx.scene.image.Image;

public class Item extends GameObject {

    private ItemType type;

    public Item(double coordinateX, double coordinateY, double width, double height, boolean visible, int id, Image image, ItemType type) {
        super(coordinateX, coordinateY, width, height, visible, id, image);
        this.type = type;
    }
}
