package cz.cvut.fel.pjv.View;

import cz.cvut.fel.pjv.Model.Player;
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

        // Pozadí baru (tmavé)
        gc.setFill(Color.DARKRED);
        gc.fillRect(20, 40, 200, 15);

        // Hodnota kyslíku
        gc.setFill(Color.CYAN);
        gc.fillRect(20, 40, 200 * oxPercentage, 15);

        // HP Bar
        gc.setFill(Color.WHITE);
        int displayHp = (int) Math.round(hpPercentage * 100);
        gc.fillText("HEALTH: " + displayHp + " %", 250, 30); // Posunuto na X=250

        // Pozadí baru (Zůstává DARKRED, aby to ladilo s grafikou kyslíku)
        gc.setFill(Color.DARKRED);
        gc.fillRect(250, 40, 200, 15);

        // Hodnota životů (Červená barva)
        gc.setFill(Color.RED);
        gc.fillRect(250, 40, 200 * hpPercentage, 15);

        if (player.isDead()) {
            gc.setFill(Color.DARKRED);
            gc.fillRect(250, 40, 200, 15);
            gc.setFill(Color.GRAY);
            gc.setFont(new Font("Arial", 80));
            gc.fillText("GAME OVER", 160, 300);
        }

        gc.restore();
    }
}