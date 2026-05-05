package cz.cvut.fel.pjv.Model;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.List;

public class GameObject {
    private double coordinateX;
    private double coordinateY;
    private double width;
    private double height;
    private boolean visible;
    private int id;
    private Image image;

    public GameObject() {}

    public GameObject(double coordinateX, double coordinateY, double width, double height) {
        this.coordinateX = coordinateX;
        this.coordinateY = coordinateY;
        this.width = width;
        this.height = height;
        this.visible = visible;
        this.id = id;
    }

    public double getCoordinateX() {
        return coordinateX;
    }

    public void setCoordinateX(double coordinateX) {
        this.coordinateX = coordinateX;
    }

    public double getCoordinateY() {
        return coordinateY;
    }

    public void setCoordinateY(double coordinateY) {
        this.coordinateY = coordinateY;
    }

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Image getImage() {
        return image;
    }

    public void setImage(Image image) {
        this.image = image;
    }

    /**
     * Updates the internal state of the object.
     * This method is often empty in the base GameObject, as specific logic
     * (e.g., player movement or oxygen countdown) is handled by specific subclasses (Player, Enemy).
     * @param deltaTime The time elapsed since the last frame (for smooth, FPS-independent movement).
     */
    public void update(double deltaTime, List<GameObject> objects) {
        // Empty method
    }

    /**
     * Checks whether this object intersects with another game object (AABB collision detection).
     * @param other Another game object to test for a collision.
     * @return true if the objects collide, false otherwise.
     */
    public boolean intersects(GameObject other) {
        if (other == null || other == this) {
            return false;
        }

        double thisCenterX = this.coordinateX + (this.width / 2);
        double thisCenterY = this.coordinateY + (this.height / 2);

        double otherCenterX = other.getCoordinateX() + (other.getWidth() / 2);
        double otherCenterY = other.getCoordinateY() + (other.getHeight() / 2);

        double distanceX = Math.abs(thisCenterX - otherCenterX);
        double distanceY = Math.abs(thisCenterY - otherCenterY);

        double hitboxScale = 0.8;

        double allowedDistanceX = (this.width * hitboxScale / 2) + (other.getWidth() * hitboxScale / 2);
        double allowedDistanceY = (this.height * hitboxScale / 2) + (other.getHeight() * hitboxScale / 2);

        return distanceX < allowedDistanceX && distanceY < allowedDistanceY;
    }
}
