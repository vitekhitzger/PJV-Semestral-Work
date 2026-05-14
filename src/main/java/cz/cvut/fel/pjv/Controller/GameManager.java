package cz.cvut.fel.pjv.Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import cz.cvut.fel.pjv.Model.GameObject;
import cz.cvut.fel.pjv.Model.Player;
import cz.cvut.fel.pjv.View.GameRenderer;
import javafx.animation.AnimationTimer;

/**
 * Manages the main game loop, updates the game state, and coordinates
 * rendering and object interactions at 60 FPS.
 */
public class GameManager {

    private final List<GameObject> gameObjects;
    private final AnimationTimer gameLoop;
    private final GameRenderer renderer;
    private static final Logger logger = Logger.getLogger(GameManager.class.getName());

    private Runnable onGameOverAction;
    private Runnable onLevelCompleteAction;

    /**
     * Sets the action to be executed when the player dies or runs out of oxygen.
     *
     * @param action The runnable action to execute on game over.
     */
    public void setOnGameOverAction(Runnable action) {
        this.onGameOverAction = action;
    }

    /**
     * Sets the action to be executed when the player successfully finishes the level.
     *
     * @param action The runnable action to execute on level completion.
     */
    public void setOnLevelCompleteAction(Runnable action) {
        this.onLevelCompleteAction = action;
    }

    /**
     * Constructs the GameManager and initializes the main AnimationTimer loop.
     *
     * @param renderer The GameRenderer used to draw the game state onto the canvas.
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
                boolean playerDied = false;
                boolean playerWon = false;

                // 1. Update all objects and check player state
                for (GameObject obj : gameObjects) {
                    obj.update(deltaTime, gameObjects);

                    if (obj instanceof Player p) {
                        if (p.isDead()) playerDied = true;
                        if (p.isWon()) playerWon = true;
                    }
                }

                // 2. Remove destroyed objects (e.g., mined ores)
                gameObjects.removeIf(GameObject::isDestroyed);

                // 3. Render the current frame
                renderer.render(gameObjects);

                // 4. Handle end game states immediately to prevent further updates
                if (playerDied) {
                    pauseGame();
                    if (onGameOverAction != null) {
                        onGameOverAction.run();
                    }
                } else if (playerWon) {
                    pauseGame();
                    if (onLevelCompleteAction != null) {
                        onLevelCompleteAction.run();
                    }
                }

                lastUpdate = now;
            }
        };
    }

    /**
     * Retrieves the Player instance from the current active objects list.
     *
     * @return Player instance, or null if not found.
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
     * Adds a generic game object to the active processing list.
     *
     * @param gameObject The GameObject to be added.
     */
    public void addGameObject(GameObject gameObject) {
        this.gameObjects.add(gameObject);
    }

    /**
     * Removes a generic game object from the active processing list.
     *
     * @param gameObject The GameObject to be removed.
     */
    public void removeGameObject(GameObject gameObject) {
        this.gameObjects.remove(gameObject);
    }

    /**
     * Returns the list of all currently active game objects.
     *
     * @return List of GameObjects.
     */
    public List<GameObject> getGameObjects() {
        return gameObjects;
    }

    /**
     * Starts or resumes the main game loop.
     */
    public void startGame() {
        this.gameLoop.start();
    }

    /**
     * Pauses the main game loop.
     */
    public void pauseGame() {
        this.gameLoop.stop();
    }
}