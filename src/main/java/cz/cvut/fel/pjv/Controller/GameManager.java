package cz.cvut.fel.pjv.Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import cz.cvut.fel.pjv.Model.GameObject;
import cz.cvut.fel.pjv.View.GameRenderer; // Tuhle třídu si vytvoříme pro vykreslování
import javafx.animation.AnimationTimer;

public class GameManager {

    private List<GameObject> gameObjects;
    private AnimationTimer gameLoop;
    private GameRenderer renderer; // Přidán renderer místo GraphicsContext
    private static final Logger logger = Logger.getLogger(GameManager.class.getName());

    public GameManager(GameRenderer renderer) {
        this.gameObjects = new ArrayList<>();
        this.renderer = renderer;
        this.gameLoop = new AnimationTimer() {
        private long lastUpdate = 0;

            @Override
            public void handle(long now) {
                if (lastUpdate == 0) {
                    lastUpdate = now;
                    return;
                }

                double deltaTime = (now - lastUpdate) / 1_000_000_000.0;

                // Overwriting coordinates
                for (GameObject obj : gameObjects) {
                    obj.update(deltaTime);
                }

                // Rendering images
                renderer.render(gameObjects);

                lastUpdate = now;
            }
        };
    }

    public void setLoggingEnabled(boolean enabled) {
        if (enabled) {
            logger.setLevel(Level.INFO);
        } else {
            logger.setLevel(Level.OFF);
        }
    }

    // Get current state
    public static boolean isLoggingEnabled() {
        Level level = logger.getLevel();
        return level != null && level != Level.OFF;
    }

    public List<GameObject> getGameObjects() {
        return gameObjects;
    }

    public void addGameObject(GameObject gameObject) {
        this.gameObjects.add(gameObject);
    }

    public void removeGameObject(GameObject gameObject) {
        this.gameObjects.remove(gameObject);
    }

    public void startGame() {
        this.gameLoop.start();
    }

    public void pauseGame() {
        this.gameLoop.stop();
    }
}