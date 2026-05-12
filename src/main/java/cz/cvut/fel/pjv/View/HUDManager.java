package cz.cvut.fel.pjv.View;

import cz.cvut.fel.pjv.Model.GameObject;
import cz.cvut.fel.pjv.Model.Player;
import cz.cvut.fel.pjv.Model.ores.IronOre;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class HUDManager {

    public void render(GraphicsContext gc, Player player) {
        if (player == null) return;

        // Player data fetching
        double maxOx = player.getMaxOxygen();
        double curOx = player.getCurrentOxygen();
        double oxPercentage = curOx / maxOx;
        double maxHp = player.getMaxHealth();
        double curHp = player.getCurrentHealth();
        double hpPercentage = curHp / maxHp;

        gc.save();

        gc.setFont(new Font("Arial", 16));

        // Oxygen Bar
        gc.setFill(Color.WHITE);
        int displayOx = (int) Math.round(oxPercentage * 100);
        gc.fillText("OXYGEN: " + displayOx + " %", 20, 30);
        gc.setFill(Color.DARKRED);
        gc.fillRect(20, 40, 200, 15);
        gc.setFill(Color.CYAN);
        gc.fillRect(20, 40, 200 * oxPercentage, 15);

        // HP Bar
        gc.setFill(Color.WHITE);
        int displayHp = (int) Math.round(hpPercentage * 100);
        gc.fillText("HEALTH: " + displayHp + " %", 250, 30); // Posunuto na X=250
        gc.setFill(Color.DARKRED);
        gc.fillRect(250, 40, 200, 15);
        gc.setFill(Color.RED);
        gc.fillRect(250, 40, 200 * hpPercentage, 15);

        // Player Inventory
        gc.setFill(Color.WHITE);
        gc.setFont(new Font("Arial", 20));
        gc.fillText("INVENTORY", 1700, 30);
        gc.fillText("Iron: " + player.getIronCount(), 1700, 60);
        gc.fillText("Copper: " + player.getCopperCount(), 1700, 90);

        // Mining interaction
        GameObject ore = player.getNearbyOre();

        if (ore != null) {
            String oreName = (ore instanceof IronOre) ? "IRON" : "COPPER";

            gc.setFill(Color.WHITE);
            gc.setFont(new Font("Arial", 24));
            gc.fillText("HOLD [E] TO MINE " + oreName, 795, 900);

            // Mining progress Bar
            double progress = player.getMiningProgress();
            if (progress > 0) {
                gc.setFill(Color.DARKGRAY);
                gc.fillRect(850, 920, 200, 20);

                gc.setFill(Color.YELLOW);
                gc.fillRect(850, 920, 200 * progress, 20);
            }
        }

        // Game over visualization
        if (player.isDead()) {
            gc.setFill(Color.DARKRED);
            gc.fillRect(250, 40, 200, 15);
            gc.setFill(Color.RED);
            gc.setFont(new Font("Arial", 80));
            gc.fillText("GAME OVER", 160, 300);
        }

        gc.restore();
    }
}