package cz.cvut.fel.pjv.Model;

import cz.cvut.fel.pjv.Controller.Main;
import javafx.scene.input.KeyCode;
import javafx.stage.Screen;
import javafx.geometry.Rectangle2D;

import java.util.List;

public class Player extends GameObject {

    public Player(double x, double y) {
        super(x, y, 35, 50);
    }

    // Player variables
    private double speed = 200.0;
    private double maxOxygen;
    private double currentOxygen;
    private int maxHealth = 100;
    private int currentHealth = 100;
    private double damageCooldown = 0.0;

    // Getters and Setters
    public void setMaxOxygen(double maxOxygen) { this.maxOxygen = maxOxygen; }
    public double getMaxOxygen() { return maxOxygen; }
    public double getCurrentOxygen() { return currentOxygen; }
    public void setCurrentOxygen(double oxygen) { this.currentOxygen = oxygen; }
    public int getMaxHealth() { return maxHealth; }
    public int getCurrentHealth() { return currentHealth; }
    public void setCurrentHealth(int health) { this.currentHealth = health; }
    public boolean isDead() { return currentHealth <= 0 || currentOxygen <= 0; }

    @Override
    public void update(double deltaTime, List<GameObject> objects) {

        if (damageCooldown > 0) {
            damageCooldown -= deltaTime;
        }

        Rectangle2D screenBounds = Screen.getPrimary().getBounds();
        double screenW = screenBounds.getWidth();
        double screenH = screenBounds.getHeight();

        double originalX = this.getCoordinateX();
        double originalY = this.getCoordinateY();

        double newX = originalX;
        double newY = originalY;

        // Player movement
        if (Main.isKeyPressed(KeyCode.W) || Main.isKeyPressed(KeyCode.UP)) {
            newY -= (speed * deltaTime);
        }
        if (Main.isKeyPressed(KeyCode.S) || Main.isKeyPressed(KeyCode.DOWN)) {
            newY += (speed * deltaTime);
        }
        if (Main.isKeyPressed(KeyCode.A) || Main.isKeyPressed(KeyCode.LEFT)) {
            newX -= (speed * deltaTime);
        }
        if (Main.isKeyPressed(KeyCode.D) || Main.isKeyPressed(KeyCode.RIGHT)) {
            newX += (speed * deltaTime);
        }

        // Map border restriction
        newX = Math.max(0, Math.min(newX, screenW - 35));
        newY = Math.max(0, Math.min(newY, screenH - 50));

        // Collision with mountain (X coordinate)
        this.setCoordinateX(newX);
        for (GameObject obj : objects) {
            if (obj instanceof Mountain && this.intersects(obj)) {
                this.setCoordinateX(originalX);
                break;
            }
        }

        // Collision with mountain (Y coordinate)
        this.setCoordinateY(newY);
        for (GameObject obj : objects) {
            if (obj instanceof Mountain && this.intersects(obj)) {
                this.setCoordinateY(originalY);
                break;
            }
        }

        // Intersecting enemy (taking damage)
        for (GameObject obj : objects) {
            if (obj instanceof Enemy && this.intersects(obj)) {
                if (damageCooldown <= 0) {
                    currentHealth = Math.max(0, currentHealth - 10);
                    damageCooldown = 0.5;

                    if (currentHealth <= 0) {

                    }
                }
            }
        }
    }
}
