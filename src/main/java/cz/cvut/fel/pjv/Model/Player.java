package cz.cvut.fel.pjv.Model;

import cz.cvut.fel.pjv.Controller.Main;
import javafx.scene.input.KeyCode;

import java.util.List;

public class Player extends GameObject {

    private double speed = 200.0;

    public Player(double x, double y) {
        super(x, y, 35, 50);
    }

    private double maxOxygen;
    private double currentOxygen;
    private int maxHealth = 100;
    private int currentHealth = 100;
    private double damageCooldown = 0.0;

    public void setMaxOxygen(double maxOxygen) { this.maxOxygen = maxOxygen; }
    public double getMaxOxygen() { return maxOxygen; }
    public double getCurrentOxygen() { return currentOxygen; }
    public void setCurrentOxygen(double oxygen) { this.currentOxygen = oxygen; }
    public int getMaxHealth() { return maxHealth; }
    public int getCurrentHealth() { return currentHealth; }
    public void setCurrentHealth(int health) { this.currentHealth = health; }

    @Override
    public void update(double deltaTime, List<GameObject> objects) {

        if (damageCooldown > 0) {
            damageCooldown -= deltaTime;
        }

        double originalX = this.getCoordinateX();
        double originalY = this.getCoordinateY();

        double newX = originalX;
        double newY = originalY;

        // 1. ZDE JE ZMĚNA: Upravujeme pouze pomocné proměnné newX a newY!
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

        // 2. Omezení na okraje mapy
        newX = Math.max(0, Math.min(newX, 800 - 50));
        newY = Math.max(0, Math.min(newY, 600 - 50));

        // 3. Řešení kolizí pro osu X
        this.setCoordinateX(newX); // Zkusíme se posunout
        for (GameObject obj : objects) {
            if (obj instanceof Mountain && this.intersects(obj)) {
                this.setCoordinateX(originalX); // Náraz! Vracíme se
                break;
            }
        }

        // 4. Řešení kolizí pro osu Y
        this.setCoordinateY(newY); // Zkusíme se posunout
        for (GameObject obj : objects) {
            if (obj instanceof Mountain && this.intersects(obj)) {
                this.setCoordinateY(originalY); // Náraz! Vracíme se
                break;
            }
        }

        for (GameObject obj : objects) {
            if (obj instanceof Enemy && this.intersects(obj)) {
                if (damageCooldown <= 0) {
                    currentHealth -= 10;
                    damageCooldown = 0.5;

                    if (currentHealth <= 0) {

                    }
                }
            }
        }
    }
}
