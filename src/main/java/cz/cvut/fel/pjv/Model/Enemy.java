package cz.cvut.fel.pjv.Model;

import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;

import java.util.List;

public class Enemy extends GameObject {

    // Enemy variables
    private double speed = 100.0;
    private double visionRadius = 250.0;

    // Random movement (wander) variables
    private double wanderDirX = 0;
    private double wanderDirY = 0;
    private double wanderTimer = 2.0;

    public Enemy(double x, double y) {
        super(x, y, 50, 50);
    }

    @Override
    public void update(double deltaTime, List<GameObject> objects) {

        double originalX = this.getCoordinateX();
        double originalY = this.getCoordinateY();

        double newX = originalX;
        double newY = originalY;

        // Finding Player instance
        Player player = null;
        for (GameObject obj : objects) {
            if (obj instanceof Player) {
                player = (Player) obj;
                break;
            }
        }

        // Vision control
        boolean isChasing = false;
        if (player != null) {
            double distance = getDistanceTo(player);
            if (distance <= visionRadius && hasLineOfSight(player, objects)) {
                isChasing = true;
            }
        }

        // Movement control
        if (isChasing) {
            // Chasing Mode
            if (originalX < player.getCoordinateX()) newX += speed * deltaTime;
            if (originalX > player.getCoordinateX()) newX -= speed * deltaTime;
            if (originalY < player.getCoordinateY()) newY += speed * deltaTime;
            if (originalY > player.getCoordinateY()) newY -= speed * deltaTime;
        } else {
            // Wandering mode
            wanderTimer += deltaTime;

            if (wanderTimer >= 1.0) {
                wanderTimer = 0;
                wanderDirX = (Math.random() * 2) - 1;
                wanderDirY = (Math.random() * 2) - 1;
            }

            newX += wanderDirX * speed * deltaTime * 0.5;
            newY += wanderDirY * speed * deltaTime * 0.5;
        }

        // Map border restriction
        newX = Math.max(0, Math.min(newX, 1920 - 35));
        newY = Math.max(0, Math.min(newY, 1080 - 50));

        // Collision with mountain (X coordinate)
        this.setCoordinateX(newX);
        for (GameObject obj : objects) {
            if (obj instanceof Mountain && this.intersects(obj)) {
                this.setCoordinateX(originalX);
                wanderTimer = 2.0;
                break;
            }
        }

        // Collision with mountain (Y coordinate)
        this.setCoordinateY(newY);
        for (GameObject obj : objects) {
            if (obj instanceof Mountain && this.intersects(obj)) {
                this.setCoordinateY(originalY);
                wanderTimer = 2.0;
                break;
            }
        }
    }

    /**
     * Pomocná metoda pro výpočet vzdálenosti mezi středy dvou objektů (Pythagorova věta).
     */
    protected double getDistanceTo(GameObject other) {
        double thisCenterX = this.getCoordinateX() + (this.getWidth() / 2);
        double thisCenterY = this.getCoordinateY() + (this.getHeight() / 2);
        double otherCenterX = other.getCoordinateX() + (other.getWidth() / 2);
        double otherCenterY = other.getCoordinateY() + (other.getHeight() / 2);

        // a^2 + b^2 = c^2
        double a = thisCenterX - otherCenterX;
        double b = thisCenterY - otherCenterY;
        return Math.sqrt((a * a) + (b * b));
    }

    /**
     * Vrhne paprsek od nepřítele k hráči a zkontroluje, zda v cestě nestojí hora.
     */
    private boolean hasLineOfSight(Player player, List<GameObject> objects) {
        double startX = this.getCoordinateX() + (this.getWidth() / 2);
        double startY = this.getCoordinateY() + (this.getHeight() / 2);
        double targetX = player.getCoordinateX() + (player.getWidth() / 2);
        double targetY = player.getCoordinateY() + (player.getHeight() / 2);

        double distance = getDistanceTo(player);

        // Rozdělíme čáru na malé kroky (kontrolujeme každých 10 pixelů)
        int steps = (int) (distance / 10);
        if (steps == 0) return true; // Hráč je v podstatě nalepený na nepříteli

        double stepX = (targetX - startX) / steps;
        double stepY = (targetY - startY) / steps;

        double currentX = startX;
        double currentY = startY;

        // Kráčíme po paprsku krok za krokem
        for (int i = 0; i < steps; i++) {
            currentX += stepX;
            currentY += stepY;

            // Kontrola, jestli tento konkrétní bod neleží uvnitř nějaké hory
            for (GameObject obj : objects) {
                if (obj instanceof Mountain) {
                    boolean hitX = currentX >= obj.getCoordinateX() && currentX <= obj.getCoordinateX() + obj.getWidth();
                    boolean hitY = currentY >= obj.getCoordinateY() && currentY <= obj.getCoordinateY() + obj.getHeight();

                    if (hitX && hitY) {
                        return false; // Paprsek narazil do hory, nepřítel hráče nevidí!
                    }
                }
            }
        }
        return true; // Paprsek došel až k hráči bez nárazu
    }
}