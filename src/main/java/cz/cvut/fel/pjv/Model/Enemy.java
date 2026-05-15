package cz.cvut.fel.pjv.Model;

import java.util.List;

/**
 * Hostile NPC that wanders randomly or chases the player when in sight.
 */
public class Enemy extends Entity {

    private double visionRadius = 250.0;
    private double wanderDirX = 0, wanderDirY = 0, wanderTimer = 2.0;

    public Enemy(double x, double y) {
        super(x, y, 50, 50, 100.0);
    }

    @Override
    public void update(double deltaTime, List<GameObject> objects) {
        Player player = findActivePlayer(objects);
        double dirX = 0, dirY = 0;

        if (player != null && getDistanceTo(player) <= visionRadius && hasLineOfSight(player, objects)) {
            // Chase mode: Calculate direction to player
            if (getCoordinateX() < player.getCoordinateX()) dirX = 1;
            else if (getCoordinateX() > player.getCoordinateX()) dirX = -1;

            if (getCoordinateY() < player.getCoordinateY()) dirY = 1;
            else if (getCoordinateY() > player.getCoordinateY()) dirY = -1;
        } else {
            // Wandering mode
            wanderTimer += deltaTime;
            if (wanderTimer >= 1.0) {
                wanderTimer = 0;
                wanderDirX = (Math.random() * 2) - 1;
                wanderDirY = (Math.random() * 2) - 1;
            }
            dirX = wanderDirX * 0.5;
            dirY = wanderDirY * 0.5;
        }

        // Execute movement and reset wander timer on collision
        if (move(dirX, dirY, deltaTime, objects)) {
            wanderTimer = 2.0; // Force new direction on next update
        }
    }

    private Player findActivePlayer(List<GameObject> objects) {
        for (GameObject obj : objects) if (obj instanceof Player) return (Player) obj;
        return null;
    }

    private boolean hasLineOfSight(Player player, List<GameObject> objects) {
        double startX = getCoordinateX() + (getWidth() / 2);
        double startY = getCoordinateY() + (getHeight() / 2);
        double targetX = player.getCoordinateX() + (player.getWidth() / 2);
        double targetY = player.getCoordinateY() + (player.getHeight() / 2);

        double distance = getDistanceTo(player);
        int steps = (int) (distance / 10);
        if (steps == 0) return true;

        double stepX = (targetX - startX) / steps;
        double stepY = (targetY - startY) / steps;

        for (int i = 1; i < steps; i++) {
            double currentX = startX + (stepX * i);
            double currentY = startY + (stepY * i);

            for (GameObject obj : objects) {
                if (obj instanceof Mountain) {
                    boolean hitX = currentX >= obj.getCoordinateX() && currentX <= (obj.getCoordinateX() + obj.getWidth());
                    boolean hitY = currentY >= obj.getCoordinateY() && currentY <= (obj.getCoordinateY() + obj.getHeight());

                    if (hitX && hitY) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    protected double getDistanceTo(GameObject other) {
        double dx = (getCoordinateX() + getWidth() / 2) - (other.getCoordinateX() + other.getWidth() / 2);
        double dy = (getCoordinateY() + getHeight() / 2) - (other.getCoordinateY() + other.getHeight() / 2);
        return Math.sqrt(dx * dx + dy * dy);
    }
}