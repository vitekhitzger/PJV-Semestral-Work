package cz.cvut.fel.pjv.Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import cz.cvut.fel.pjv.Model.GameObject;
import cz.cvut.fel.pjv.Model.Player;
import cz.cvut.fel.pjv.View.GameRenderer;
import javafx.animation.AnimationTimer;

/**
 * Manages the main game loop, updates the game state, and coordinates
 * rendering and object interactions.
 */
public class GameManager {

    private List<GameObject> gameObjects;
    private AnimationTimer gameLoop;
    private GameRenderer renderer;
    private static final Logger logger = Logger.getLogger(GameManager.class.getName());

    // Callbacks for game state changes
    private Runnable onGameOverAction;
    private Runnable onLevelCompleteAction;

    public void setOnGameOverAction(Runnable action) {
        this.onGameOverAction = action;
    }

    public void setOnLevelCompleteAction(Runnable action) {
        this.onLevelCompleteAction = action;
    }

    public GameManager(GameRenderer renderer) {
        this.gameObjects = new ArrayList<>();
        this.renderer = renderer;
        logger.fine("Initializing GameManager and AnimationTimer...");

        this.gameLoop = new AnimationTimer() {
            private long lastUpdate = 0;

            @Override
            public void handle(long now) {
                if (lastUpdate == 0) {
                    lastUpdate = now;
                    return;
                }

                double deltaTime = (now - lastUpdate) / 1_000_000_000.0;

                boolean playerDied = false;
                boolean playerWon = false;

                // 1. Update all objects
                for (GameObject obj : gameObjects) {
                    obj.update(deltaTime, gameObjects);

                    // Check player status
                    if (obj instanceof Player) {
                        Player p = (Player) obj;
                        if (p.isDead()) playerDied = true;
                        if (p.isWon()) playerWon = true;
                    }
                }

                // 2. Remove destroyed objects (e.g., mined ores)
                gameObjects.removeIf(GameObject::isDestroyed);

                // 3. Render the current frame
                renderer.render(gameObjects);

                // 4. Handle end game states immediately
                if (playerDied) {
                    pauseGame(); // Stop current loop
                    if (onGameOverAction != null) {
                        onGameOverAction.run(); // Trigger restart
                    }
                } else if (playerWon) {
                    pauseGame(); // Stop current loop
                    if (onLevelCompleteAction != null) {
                        onLevelCompleteAction.run(); // Trigger next level
                    }
                }

                lastUpdate = now;
            }
        };
    }

    /**
     * @return Player instance from GameObject list or null if not found.
     */
    public Player getPlayer() {
        for (GameObject obj : gameObjects) {
            if (obj instanceof Player) {
                return (Player) obj;
            }
        }
        return null;
    }

    public void addGameObject(GameObject gameObject) {
        this.gameObjects.add(gameObject);
    }

    public void removeGameObject(GameObject gameObject) {
        this.gameObjects.remove(gameObject);
    }

    public List<GameObject> getGameObjects() {
        return gameObjects;
    }

    public void startGame() {
        this.gameLoop.start();
    }

    public void pauseGame() {
        this.gameLoop.stop();
    }
}