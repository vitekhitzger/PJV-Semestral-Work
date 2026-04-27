package cz.cvut.fel.pjv.Model;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class GameObject {
    private double coordinateX;
    private double coordinateY;
    private double width;
    private double height;
    private boolean visible;
    private int id;
    private Image image;

    public GameObject() {}

    public GameObject(double coordinateX, double coordinateY, double width, double height, boolean visible, int id, Image image) {
        this.coordinateX = coordinateX;
        this.coordinateY = coordinateY;
        this.width = width;
        this.height = height;
        this.visible = visible;
        this.id = id;
        this.image = image;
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
     * Renders the object on the canvas if it is visible and has a texture.
     * @param gc The GraphicsContext serving as the drawing canvas in JavaFX.
     */
    public void render(GraphicsContext gc) {
        if (this.visible && this.image != null) {
            // gc.drawImage(image, position X, position Y, width, height)
            gc.drawImage(this.image, this.coordinateX, this.coordinateY, this.width, this.height);
        }
    }

    /**
     * Updates the internal state of the object.
     * This method is often empty in the base GameObject, as specific logic
     * (e.g., player movement or oxygen countdown) is handled by specific subclasses (Player, Enemy).
     * @param deltaTime The time elapsed since the last frame (for smooth, FPS-independent movement).
     */
    public void update(double deltaTime) {
        // Empty method
        // Other objects will Override this method and will provide its own logic
    }

    /**
     * Checks whether this object intersects with another game object (AABB collision detection).
     * @param other Another game object to test for a collision.
     * @return true if the objects collide, false otherwise.
     */
    public boolean intersects(GameObject other) {
        // Check to ensure we are not comparing the object with itself or with a null object
        if (other == null || other == this) {
            return false;
        }

        // Condition for the intersection of two rectangles
        return (this.coordinateX < other.getCoordinateX() + other.getWidth() &&
                this.coordinateX + this.width > other.getCoordinateX() &&
                this.coordinateY < other.getCoordinateY() + other.getHeight() &&
                this.coordinateY + this.height > other.getCoordinateY());
    }
}
