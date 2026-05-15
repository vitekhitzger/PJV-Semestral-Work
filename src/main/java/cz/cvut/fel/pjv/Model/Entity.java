package cz.cvut.fel.pjv.Model;

import java.util.List;

/**
 * Base class for all mobile game objects.
 * Handles movement logic, map boundaries, and basic collision resolution.
 */
public abstract class Entity extends GameObject {

    protected double speed;
    protected static final double MAP_WIDTH = 1920.0;
    protected static final double MAP_HEIGHT = 1080.0;

    public Entity(double x, double y, double width, double height, double speed) {
        super(x, y, width, height);
        this.speed = speed;
    }

    /**
     * Moves the entity in a given direction while handling collisions and map boundaries.
     * Separates X and Y movement to allow sliding along obstacles.
     *
     * @param dirX Horizontal direction (-1.0 to 1.0).
     * @param dirY Vertical direction (-1.0 to 1.0).
     * @param deltaTime Time elapsed since the last update.
     * @param objects List of all objects for collision checking.
     * @return True if a collision occurred during movement.
     */
    protected boolean move(double dirX, double dirY, double deltaTime, List<GameObject> objects) {
        double originalX = getCoordinateX();
        double originalY = getCoordinateY();
        boolean collided = false;

        // --- Handle X Movement ---
        if (dirX != 0) {
            setCoordinateX(originalX + (dirX * speed * deltaTime));
            applyMapBoundaries();
            if (checkCollision(objects)) {
                setCoordinateX(originalX);
                collided = true;
            }
        }

        // --- Handle Y Movement ---
        if (dirY != 0) {
            setCoordinateY(originalY + (dirY * speed * deltaTime));
            applyMapBoundaries();
            if (checkCollision(objects)) {
                setCoordinateY(originalY);
                collided = true;
            }
        }

        return collided;
    }

    /**
     * Ensures the entity stays within the defined logical map limits.
     */
    private void applyMapBoundaries() {
        setCoordinateX(Math.max(0, Math.min(getCoordinateX(), MAP_WIDTH - getWidth())));
        setCoordinateY(Math.max(0, Math.min(getCoordinateY(), MAP_HEIGHT - getHeight())));
    }

    /**
     * Checks for intersections with impassable objects like Mountains.
     *
     * @param objects List of objects to check against.
     * @return True if intersecting a Mountain.
     */
    private boolean checkCollision(List<GameObject> objects) {
        for (GameObject obj : objects) {
            if (obj instanceof Mountain && this.intersects(obj)) {
                return true;
            }
        }
        return false;
    }

    public double getSpeed() { return speed; }
    public void setSpeed(double speed) { this.speed = speed; }
}