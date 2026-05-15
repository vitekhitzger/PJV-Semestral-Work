package cz.cvut.fel.pjv.Model;

import cz.cvut.fel.pjv.Controller.Main;
import cz.cvut.fel.pjv.Model.ores.CopperOre;
import cz.cvut.fel.pjv.Model.ores.IronOre;
import javafx.scene.input.KeyCode;
import java.util.List;

/**
 * Represents the human player controlled by keyboard input.
 * Manages inventory, oxygen levels, and mining interactions.
 */
public class Player extends Entity {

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

    // Inventory counts
    private int ironCount, copperCount, circuitCount, batteryCount,
            enginePartCount, navChipCount, fuelCellCount = 0;

    public Player(double x, double y) {
        super(x, y, 35, 50, 200.0);
    }

    @Override
    public void update(double deltaTime, List<GameObject> objects) {
        if (damageCooldown > 0) damageCooldown -= deltaTime;

        // 1. Calculate direction based on input
        double dirX = 0;
        double dirY = 0;
        if (Main.isKeyPressed(KeyCode.W) || Main.isKeyPressed(KeyCode.UP)) dirY--;
        if (Main.isKeyPressed(KeyCode.S) || Main.isKeyPressed(KeyCode.DOWN)) dirY++;
        if (Main.isKeyPressed(KeyCode.A) || Main.isKeyPressed(KeyCode.LEFT)) dirX--;
        if (Main.isKeyPressed(KeyCode.D) || Main.isKeyPressed(KeyCode.RIGHT)) dirX++;

        // 2. Perform movement via base class
        move(dirX, dirY, deltaTime, objects);

        // 3. Handle specific interactions (Damage, Mining, Scanning)
        handleCombat(objects);
        handleMining(deltaTime, objects);
        scanNearbyInteractions(objects);
    }

    /**
     * Checks for collisions with enemies and applies damage during cooldown windows.
     */
    private void handleCombat(List<GameObject> objects) {
        for (GameObject obj : objects) {
            if (obj instanceof Enemy && this.intersects(obj)) {
                if (damageCooldown <= 0) {
                    currentHealth = Math.max(0, currentHealth - 10);
                    damageCooldown = 0.5;
                }
            }
        }
    }

    /**
     * Logic for mining ores when holding the [E] key.
     */
    private void handleMining(double deltaTime, List<GameObject> objects) {
        nearbyOre = null;
        for (GameObject obj : objects) {
            if (!obj.isDestroyed() && (obj instanceof IronOre || obj instanceof CopperOre) && this.intersects(obj)) {
                nearbyOre = obj;
                break;
            }
        }

        if (nearbyOre != null && Main.isKeyPressed(KeyCode.E)) {
            miningProgress += deltaTime;
            if (miningProgress >= 1.0) {
                if (nearbyOre instanceof IronOre) ironCount++;
                else copperCount++;
                nearbyOre.setDestroyed(true);
                miningProgress = 0.0;
            }
        } else {
            miningProgress = 0.0;
        }
    }

    /**
     * Scans for interactive objects like terminals or the escape module.
     */
    private void scanNearbyInteractions(List<GameObject> objects) {
        nearbyTerminal = null;
        nearbyEscapeModule = null;
        for (GameObject obj : objects) {
            if (obj instanceof AITerminal && this.intersects(obj)) nearbyTerminal = obj;
            if (obj instanceof EscapeModule && this.intersects(obj)) nearbyEscapeModule = obj;
        }
    }

    // Getters and Setters
    public boolean hasItem(String itemName, int amount) {
        return switch (itemName) {
            case "Iron" -> ironCount >= amount;
            case "Copper" -> copperCount >= amount;
            case "Electronic Circuit" -> circuitCount >= amount;
            case "Battery" -> batteryCount >= amount;
            case "Engine Part" -> enginePartCount >= amount;
            case "Navigation Chip" -> navChipCount >= amount;
            case "Fuel Cell" -> fuelCellCount >= amount;
            default -> false;
        };
    }

    public boolean isDead() { return currentHealth <= 0 || currentOxygen <= 0; }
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
    public GameObject getNearbyEscapeModule() { return nearbyEscapeModule; }
    public boolean isWon() { return won; }
    public void setWon(boolean won) { this.won = won; }
}