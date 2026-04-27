package cz.cvut.fel.pjv.Controller;

import java.util.ArrayList;
import java.util.List;

import cz.cvut.fel.pjv.Model.GameObject;
import cz.cvut.fel.pjv.View.GameRenderer; // Tuhle třídu si vytvoříme pro vykreslování
import javafx.animation.AnimationTimer;

public class GameManager {

    private List<GameObject> gameObjects;
    private AnimationTimer gameLoop;
    private GameRenderer renderer; // Přidán renderer místo GraphicsContext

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

                // 1. LOGIKA (Model) - jen přepočítáme souřadnice
                for (GameObject obj : gameObjects) {
                    obj.update(deltaTime);
                }

                // 2. VYKRESLOVÁNÍ (View) - předáme objekty rendereru, ať se postará
                renderer.render(gameObjects);

                lastUpdate = now;
            }
        };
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