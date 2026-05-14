package cz.cvut.fel.pjv.View;

import cz.cvut.fel.pjv.Controller.Main;
import cz.cvut.fel.pjv.Model.EscapeModule;
import cz.cvut.fel.pjv.Model.GameObject;
import cz.cvut.fel.pjv.Model.Player;
import cz.cvut.fel.pjv.Model.ores.IronOre;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment; // Nezapomeň na tento import!

public class HUDManager {

    private static final double SCREEN_WIDTH = 1920.0;
    private static final double SCREEN_HEIGHT = 1080.0;

    public void render(GraphicsContext gc, Player player) {
        if (player == null) return;

        // Player data fetching
        double maxOx = player.getMaxOxygen();
        double curOx = player.getCurrentOxygen();
        double oxPercentage = curOx / maxOx;
        double maxHp = player.getMaxHealth();
        double curHp = player.getCurrentHealth();
        double hpPercentage = curHp / maxHp;

        GameObject terminal = player.getNearbyTerminal();
        GameObject ore = player.getNearbyOre();

        gc.save();
        gc.setFont(new Font("Arial", 16));
        gc.setTextAlign(TextAlignment.LEFT);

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
        gc.fillText("HEALTH: " + displayHp + " %", 250, 30);
        gc.setFill(Color.DARKRED);
        gc.fillRect(250, 40, 200, 15);
        gc.setFill(Color.RED);
        gc.fillRect(250, 40, 200 * hpPercentage, 15);

        // Level number
        gc.setFill(Color.WHITE);
        gc.setFont(new Font("Arial", 40));
        gc.fillText("Level " + Main.getCurrentLevel(), SCREEN_WIDTH / 2 - 50, 50);

        // Player Inventory
        gc.setFill(Color.WHITE);
        gc.setFont(new Font("Arial", 20));
        gc.fillText("INVENTORY", 20, 90);

        if (player.getIronCount() != 0) {gc.fillText("Iron: " + player.getIronCount(), 20, 120);}
        if (player.getCopperCount() != 0) {gc.fillText("Copper: " + player.getCopperCount(), 20, 150);}
        if (player.getCircuitCount() != 0) {gc.fillText("Circuit: " + player.getCircuitCount(), 20, 180);}
        if (player.getBatteryCount() != 0) {gc.fillText("Battery: " + player.getBatteryCount(), 20, 210);}
        if (player.getEnginePartCount() != 0) {gc.fillText("Engine Part: " + player.getEnginePartCount(), 20, 240);}
        if (player.getNavChipCount() != 0) {gc.fillText("Navigation Chip: " + player.getNavChipCount(), 20, 270);}
        if (player.getFuelCellCount() != 0) {gc.fillText("Fuel Cell: " + player.getFuelCellCount(), 20, 300);}

        gc.setTextAlign(TextAlignment.CENTER);

        // Mining interaction
        if (ore != null) {
            String oreName = (ore instanceof IronOre) ? "IRON" : "COPPER";

            gc.setFill(Color.WHITE);
            gc.setFont(new Font("Arial", 24));
            gc.fillText("HOLD [E] TO MINE " + oreName, SCREEN_WIDTH / 2, 900);

            // Mining progress Bar
            double progress = player.getMiningProgress();
            if (progress > 0) {
                double barWidth = 200;
                double startX = (SCREEN_WIDTH - barWidth) / 2.0;

                gc.setFill(Color.DARKGRAY);
                gc.fillRect(startX, 920, barWidth, 20);

                gc.setFill(Color.YELLOW);
                gc.fillRect(startX, 920, barWidth * progress, 20);
            }
        }

        // Terminal interaction
        if (terminal != null) {
            gc.setFill(Color.WHITE);
            gc.setFont(new Font("Arial", 24));
            gc.fillText("PRESS [C] TO OPEN CRAFTING MENU", SCREEN_WIDTH / 2, 900);
        }

        // Game over visualization
        if (player.isDead()) {
            gc.setFill(Color.DARKRED);
            gc.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

            gc.setFill(Color.RED);
            gc.setFont(new Font("Arial", 120));

            gc.fillText("GAME OVER", SCREEN_WIDTH / 2, SCREEN_HEIGHT / 2);
        }

        // EscapeModule interaction
        if (player.getNearbyEscapeModule() != null && !player.isWon()) {
            EscapeModule em = (EscapeModule) player.getNearbyEscapeModule();
            gc.setFill(Color.WHITE);
            gc.setFont(new Font("Arial", 24));

            String text = "PRESS [F] TO REPAIR (Requires: " + em.getRequiredItemAmount() + "x " + em.getRequiredItemName() + ")";
            gc.fillText(text, SCREEN_WIDTH / 2, 850);
        }
        gc.restore();
    }
}