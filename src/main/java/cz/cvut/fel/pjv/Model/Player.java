package cz.cvut.fel.pjv.Model;

import cz.cvut.fel.pjv.Controller.GameManager;
import cz.cvut.fel.pjv.Controller.Main;
import cz.cvut.fel.pjv.Model.ores.CopperOre;
import cz.cvut.fel.pjv.Model.ores.IronOre;
import javafx.scene.input.KeyCode;
import javafx.stage.Screen;
import javafx.geometry.Rectangle2D;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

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
    private double miningProgress = 0.0;
    private GameObject nearbyOre = null;
    private GameObject nearbyTerminal = null;
    private GameObject nearbyEscapeModule = null;
    private boolean won = false;
    private static final Logger logger = Logger.getLogger(Player.class.getName());

    // Player inventory
    private int ironCount = 0;
    private int copperCount = 0;
    private int circuitCount = 0;
    private int batteryCount = 0;
    private int enginePartCount = 0;
    private int navChipCount = 0;
    private int fuelCellCount = 0;

    // Getters and Setters
    public double getMaxOxygen() { return maxOxygen; }
    public double getCurrentOxygen() { return currentOxygen; }
    public int getMaxHealth() { return maxHealth; }
    public int getCurrentHealth() { return currentHealth; }
    public int getIronCount() { return ironCount; }
    public int getCopperCount() { return copperCount; }
    public double getMiningProgress() { return miningProgress; }
    public GameObject getNearbyOre() { return nearbyOre; }
    public GameObject getNearbyTerminal() { return nearbyTerminal; }
    public int getCircuitCount() { return circuitCount; }
    public int getBatteryCount() { return batteryCount; }
    public int getEnginePartCount() { return enginePartCount; }
    public int getNavChipCount() { return navChipCount; }
    public int getFuelCellCount() { return fuelCellCount; }
    public void setMaxOxygen(double maxOxygen) { this.maxOxygen = maxOxygen; }
    public void setCurrentOxygen(double oxygen) { this.currentOxygen = oxygen; }
    public void setIronCount(int count) { this.ironCount = count; }
    public void setCurrentHealth(int health) { this.currentHealth = health; }
    public void setCopperCount(int count) { this.copperCount = count; }
    public void setCircuitCount(int count) { this.circuitCount = count; }
    public void setBatteryCount(int count) { this.batteryCount = count; }
    public void setFuelCellCount(int count) { this.fuelCellCount = count; }
    public void setEnginePartCount(int count) { this.enginePartCount = count; }
    public void setNavChipCount(int count) { this.navChipCount = count; }
    public boolean isDead() { return currentHealth <= 0 || currentOxygen <= 0; }
    public GameObject getNearbyEscapeModule() { return nearbyEscapeModule; }
    public boolean isWon() { return won; }
    public void setWon(boolean won) { this.won = won; }

    // Helping method
    public boolean hasItem(String itemName, int amount) {
        switch (itemName) {
            case "Iron": return ironCount >= amount;
            case "Copper": return copperCount >= amount;
            case "Electronic Circuit": return circuitCount >= amount;
            case "Battery": return batteryCount >= amount;
            case "Engine Part": return enginePartCount >= amount;
            case "Navigation Chip": return navChipCount >= amount;
            case "Fuel Cell": return fuelCellCount >= amount;
            default: return false;
        }
    }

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
        newX = Math.max(0, Math.min(newX, 1920 - 35));
        newY = Math.max(0, Math.min(newY, 1080 - 50));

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
                    logger.log(Level.FINEST, "Player is intersecting Enemy");

                    if (currentHealth <= 0) {

                    }
                }
            }
        }

        // Intersecting Ore
        GameObject currentOre = null;

        for (GameObject obj : objects) {
            if (!obj.isDestroyed() && (obj instanceof IronOre || obj instanceof CopperOre) && this.intersects(obj)) {
                currentOre = obj;
                logger.log(Level.FINEST, "Player is intersecting Ore");
                break;
            }
        }

        // Mining logic
        if (currentOre != null) {
            if (Main.isKeyPressed(KeyCode.E)) {
                miningProgress += deltaTime;

                if (miningProgress >= 1.0) {
                    if (currentOre instanceof IronOre) ironCount++;
                    if (currentOre instanceof CopperOre) copperCount++;

                    currentOre.setDestroyed(true);
                    miningProgress = 0.0;
                    currentOre = null;
                }
            } else {
                miningProgress = 0.0;
            }
        } else {
            miningProgress = 0.0;
        }

        this.nearbyOre = currentOre;

        // Intersecting AITerminal
        this.nearbyTerminal = null;
        for (GameObject obj : objects) {
            if (obj instanceof AITerminal && this.intersects(obj)) {
                this.nearbyTerminal = obj;
                logger.log(Level.FINEST, "Player is intersecting AITerminal");
                break;
            }
        }

        // Intersecting EscapeModule
        this.nearbyEscapeModule = null;
        for (GameObject obj : objects) {
            if (obj instanceof EscapeModule && this.intersects(obj)) {
                this.nearbyEscapeModule = obj;
                logger.log(Level.FINEST, "Player is intersecting EscapeModule");
                break;
            }
        }
    }
}
