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

    private Runnable onGameOverAction;

    /**
     * Sets the action to be executed when the game is over.
     *
     * @param action The runnable action to execute on game over.
     */
    public void setOnGameOverAction(Runnable action) {
        this.onGameOverAction = action;
    }

    /**
     * Constructs the GameManager and initializes the main game loop.
     *
     * @param renderer The GameRenderer used to draw the game state onto the screen.
     */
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
                boolean isGameOver = false;

                // Overwriting coordinates
                for (GameObject obj : gameObjects) {
                    obj.update(deltaTime, gameObjects);

                    // Death detection
                    if (obj instanceof Player) {
                        Player p = (Player) obj;
                        if (p.isDead() || p.isWon()) {
                            isGameOver = true;
                        }
                    }
                }

                gameObjects.removeIf(GameObject::isDestroyed);

                renderer.render(gameObjects);

                if (isGameOver) {
                    logger.info("Game Over detected in the game loop.");
                    pauseGame();

                    if (onGameOverAction != null) {
                        logger.fine("Executing Game Over callback action.");
                        onGameOverAction.run();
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

    /**
     * Adds a game object to the active objects list.
     *
     * @param gameObject The GameObject to be added.
     */
    public void addGameObject(GameObject gameObject) {
        this.gameObjects.add(gameObject);
        logger.finest("Added GameObject: " + gameObject.getClass().getSimpleName());
    }

    /**
     * Removes a game object from the active objects list.
     *
     * @param gameObject The GameObject to be removed.
     */
    public void removeGameObject(GameObject gameObject) {
        this.gameObjects.remove(gameObject);
        logger.finest("Removed GameObject: " + gameObject.getClass().getSimpleName());
    }

    /**
     * Returns the list of all active game objects.
     *
     * @return A list of current GameObjects.
     */
    public List<GameObject> getGameObjects() {
        return gameObjects;
    }

    /**
     * Starts the main game loop.
     */
    public void startGame() {
        logger.info("Game loop started.");
        this.gameLoop.start();
    }

    /**
     * Pauses the main game loop.
     */
    public void pauseGame() {
        logger.info("Game loop paused.");
        this.gameLoop.stop();
    }
}