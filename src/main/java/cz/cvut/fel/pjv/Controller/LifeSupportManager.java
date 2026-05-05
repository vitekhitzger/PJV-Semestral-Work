package cz.cvut.fel.pjv.Controller;

import cz.cvut.fel.pjv.Model.EscapeModule;
import cz.cvut.fel.pjv.Model.GameObject;
import cz.cvut.fel.pjv.Model.Player;
import javafx.concurrent.Service;
import javafx.concurrent.Task;

import java.util.List;

// Místo Runnable teď dědíme ze Service<Void>
public class LifeSupportManager extends Service<Void> {

    private Player player;
    private EscapeModule escapeModule;

    public LifeSupportManager(List<GameObject> objects) {
        for (GameObject obj : objects) {
            if (obj instanceof Player) {
                this.player = (Player) obj;
            } else if (obj instanceof EscapeModule) {
                this.escapeModule = (EscapeModule) obj;
            }
        }
    }

    // Metoda createTask je jádrem každého Service. Tady se tvoří vlákno.
    @Override
    protected Task<Void> createTask() {
        return new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                // isCancelled() nahrazuje tvoji proměnnou isRunning
                while (!isCancelled()) {
                    // Vlákno se uspí
                    Thread.sleep(100);

                    if (player != null && escapeModule != null) {
                        double currentO2 = player.getCurrentOxygen();

                        if (player.intersects(escapeModule)) {
                            double newO2 = Math.min(currentO2 + 5, player.getMaxOxygen());
                            player.setCurrentOxygen(newO2);
                        } else {
                            if (currentO2 > 0) {
                                player.setCurrentOxygen(currentO2 - 1);
                            } else {
                                // Tady později vyvoláš Game Over
                            }
                        }
                    }
                }
                return null;
            }
        };
    }
}