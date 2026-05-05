package cz.cvut.fel.pjv.Model;

import java.util.List;

public class Enemy extends GameObject {

    private double speed = 100.0; // Nepřítel je o něco pomalejší než hráč (ten má 200)
    private double visionRadius = 200.0; // Jak daleko dohlédne

    // Proměnné pro náhodný pohyb
    private double wanderDirX = 0;
    private double wanderDirY = 0;
    private double wanderTimer = 2.0; // Aby se hned na začátku rozešel

    public Enemy(double x, double y) {
        super(x, y, 50, 50);
    }

    @Override
    public void update(double deltaTime, List<GameObject> objects) {

        // Finding Player instance
        Player player = null;
        for (GameObject obj : objects) {
            if (obj instanceof Player) {
                player = (Player) obj;
                break;
            }
        }

        double originalX = this.getCoordinateX();
        double originalY = this.getCoordinateY();
        double newX = originalX;
        double newY = originalY;

        // Vision control
        boolean isChasing = false;
        if (player != null) {
            double distance = getDistanceTo(player);
            if (distance <= visionRadius) {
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

            // Každé 2 vteřiny změníme náhodně směr
            if (wanderTimer >= 1.0) {
                wanderTimer = 0;
                // Generuje náhodné číslo od -1.0 do 1.0 pro osy X a Y
                wanderDirX = (Math.random() * 2) - 1;
                wanderDirY = (Math.random() * 2) - 1;
            }

            newX += wanderDirX * speed * deltaTime * 0.5;
            newY += wanderDirY * speed * deltaTime * 0.5;
        }

        // Map border restriction
        newX = Math.max(0, Math.min(newX, 800 - 50));
        newY = Math.max(0, Math.min(newY, 600 - 50));

        // Mountain collision
        this.setCoordinateX(newX);
        for (GameObject obj : objects) {
            if (obj instanceof Mountain && this.intersects(obj)) {
                this.setCoordinateX(originalX);
                wanderTimer = 2.0; // Pokud narazí do zdi při bloumání, hned se otočí
                break;
            }
        }

        this.setCoordinateY(newY);
        for (GameObject obj : objects) {
            if (obj instanceof Mountain && this.intersects(obj)) {
                this.setCoordinateY(originalY);
                wanderTimer = 2.0; // Pokud narazí do zdi při bloumání, hned se otočí
                break;
            }
        }
    }

    /**
     * Pomocná metoda pro výpočet vzdálenosti mezi středy dvou objektů (Pythagorova věta).
     */
    private double getDistanceTo(GameObject other) {
        double thisCenterX = this.getCoordinateX() + (this.getWidth() / 2);
        double thisCenterY = this.getCoordinateY() + (this.getHeight() / 2);
        double otherCenterX = other.getCoordinateX() + (other.getWidth() / 2);
        double otherCenterY = other.getCoordinateY() + (other.getHeight() / 2);

        // a^2 + b^2 = c^2
        double a = thisCenterX - otherCenterX;
        double b = thisCenterY - otherCenterY;
        return Math.sqrt((a * a) + (b * b));
    }
}