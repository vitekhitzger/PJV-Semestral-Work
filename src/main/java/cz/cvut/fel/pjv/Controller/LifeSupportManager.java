package cz.cvut.fel.pjv.Controller;

import cz.cvut.fel.pjv.Model.EscapeModule;
import cz.cvut.fel.pjv.Model.GameObject;
import cz.cvut.fel.pjv.Model.Player;
import java.util.List;

public class LifeSupportManager implements Runnable {

    private Player player;
    private EscapeModule escapeModule;
    private boolean isRunning = true;

    public LifeSupportManager(List<GameObject> objects) {
        for (GameObject obj : objects) {
            if (obj instanceof Player) {
                this.player = (Player) obj;
            } else if (obj instanceof EscapeModule) {
                this.escapeModule = (EscapeModule) obj;
            }
        }
    }

    @Override
    public void run() {
        // Vlákno běží, dokud aplikaci neukončíme
        while (isRunning) {
            try {
                Thread.sleep(200);

                if (player != null && escapeModule != null) {

                    double currentO2 = player.getCurrentOxygen();

                    if (player.intersects(escapeModule)) {
                        double newO2 = Math.min(currentO2 + 5, player.getMaxOxygen());
                        player.setCurrentOxygen(newO2);
                    } else {
                        if (currentO2 > 0) {
                            player.setCurrentOxygen(currentO2 - 1);
                        } else {
                            // Game over
                        }
                    }
                }

            } catch (InterruptedException e) {
                isRunning = false;
            }
        }
    }

    // Metoda pro bezpečné ukončení vlákna při zavření okna hry
    public void stop() {
        this.isRunning = false;
    }
}