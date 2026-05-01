package cz.cvut.fel.pjv.Model;

import cz.cvut.fel.pjv.Controller.Main;
import javafx.scene.input.KeyCode;

public class Player extends GameObject {

    private double speed = 200.0;

    public Player(double x, double y) {
        super(x, y, 50, 50);
    }

    private double maxOxygen = 100;
    private double currentOxygen = 100;

    public void setMaxOxygen(double maxOxygen) { this.maxOxygen = maxOxygen; }
    public double getMaxOxygen() { return maxOxygen; }
    public double getCurrentOxygen() { return currentOxygen; }
    public void setCurrentOxygen(double oxygen) { this.currentOxygen = oxygen; }

    @Override
    public void update(double deltaTime) {
        // Kontrolujeme stisknuté klávesy (WASD nebo šipky)
        // a měníme souřadnice podle uplynulého času (deltaTime),
        // aby byl pohyb plynulý bez ohledu na rychlost počítače.

        if (Main.isKeyPressed(KeyCode.W) || Main.isKeyPressed(KeyCode.UP)) {
            this.setCoordinateY(this.getCoordinateY() - (speed * deltaTime));
        }
        if (Main.isKeyPressed(KeyCode.S) || Main.isKeyPressed(KeyCode.DOWN)) {
            this.setCoordinateY(this.getCoordinateY() + (speed * deltaTime));
        }
        if (Main.isKeyPressed(KeyCode.A) || Main.isKeyPressed(KeyCode.LEFT)) {
            this.setCoordinateX(this.getCoordinateX() - (speed * deltaTime));
        }
        if (Main.isKeyPressed(KeyCode.D) || Main.isKeyPressed(KeyCode.RIGHT)) {
            this.setCoordinateX(this.getCoordinateX() + (speed * deltaTime));
        }
    }
}
