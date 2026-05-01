package cz.cvut.fel.pjv.View;

import cz.cvut.fel.pjv.Model.Player;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class HUDManager {

    public void render(GraphicsContext gc, Player player) {
        if (player == null) return;

        double maxOx = player.getMaxOxygen();
        double curOx = player.getCurrentOxygen();

        // Výpočet procent (např. 0.8 pro 80%)
        double percentage = curOx / maxOx;

        // 1. Zrušíme případnou lupu z GameRendereru, aby byl HUD statický na obrazovce
        gc.save();

        // 2. Vykreslení textu
        gc.setFill(Color.WHITE);
        gc.setFont(new Font("Arial", 16));
        // Zaokrouhlíme na celé číslo
        int displayPercent = (int) Math.round(percentage * 100);
        gc.fillText("OXYGEN: " + displayPercent + " %", 20, 30);

        // 3. Vykreslení pozadí baru (tmavě červená - prázdný prostor)
        gc.setFill(Color.DARKRED);
        gc.fillRect(20, 40, 200, 15);

        // 4. Vykreslení aktuálního stavu (světle modrá - naplněno)
        gc.setFill(Color.CYAN);
        gc.fillRect(20, 40, 200 * percentage, 15);

        // Vrátíme štětec do původního stavu
        gc.restore();
    }
}