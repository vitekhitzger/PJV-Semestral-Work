package cz.cvut.fel.pjv.Controller;

import cz.cvut.fel.pjv.Model.EscapeModule;
import cz.cvut.fel.pjv.Model.GameObject;
import cz.cvut.fel.pjv.Model.Player;
import javafx.concurrent.Service;
import javafx.concurrent.Task;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service that runs on a background thread managing the player's life support systems.
 * It handles oxygen depletion over time and replenishment when near an Escape Module.
 */
public class LifeSupportManager extends Service<Void> {

    private static final Logger logger = Logger.getLogger(LifeSupportManager.class.getName());

    private Player player;
    private EscapeModule escapeModule;

    /**
     * Constructs the LifeSupportManager by locating the Player and EscapeModule
     * within the provided list of game objects.
     *
     * @param objects The list of all current game objects loaded in the level.
     */
    public LifeSupportManager(List<GameObject> objects) {
        for (GameObject obj : objects) {
            if (obj instanceof Player) {
                this.player = (Player) obj;
            } else if (obj instanceof EscapeModule) {
                this.escapeModule = (EscapeModule) obj;
            }
        }
        logger.log(Level.INFO, "LifeSupportManager initialized. Player found: {0}", (player != null));
    }

    /**
     * Creates the background task responsible for updating the player's oxygen levels.
     *
     * @return A Task representing the background oxygen management logic.
     */
    @Override
    protected Task<Void> createTask() {
        return new Task<>() {
            @Override
            protected Void call() {
                logger.log(Level.INFO, "Life support background thread started.");

                while (!isCancelled()) {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        // Restore interrupted state to allow proper thread termination
                        Thread.currentThread().interrupt();
                        break;
                    }

                    if (player != null && escapeModule != null) {
                        double currentO2 = player.getCurrentOxygen();

                        if (player.isDead()) {
                            logger.log(Level.INFO, "Player is dead. Canceling life support thread.");
                            cancel();
                            continue;
                        }

                        // Replenish oxygen if near the module, otherwise deplete
                        if (player.intersects(escapeModule)) {
                            double newO2 = Math.min(currentO2 + 5, player.getMaxOxygen());
                            player.setCurrentOxygen(newO2);
                        } else {
                            if (currentO2 > 0) {
                                player.setCurrentOxygen(currentO2 - 1);
                            }
                        }
                    }
                }

                logger.log(Level.INFO, "Life support background thread terminated.");
                return null;
            }
        };
    }
}