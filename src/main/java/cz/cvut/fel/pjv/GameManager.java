package cz.cvut.fel.pjv;

import java.util.ArrayList;
import java.util.List;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.GraphicsContext;

public class GameManager {

    private List<GameObject> gameObjects;
    private AnimationTimer gameLoop;
    private GraphicsContext gc;

    /**
     * Constructor of the GameManager.
     * @param gc GraphicsContext from JavaFX Canvas.
     */
    public GameManager(GraphicsContext gc) {
        this.gameObjects = new ArrayList<>();
        this.gc = gc;

        // Creation of the game loop
        this.gameLoop = new AnimationTimer() {
            private long lastUpdate = 0;

            @Override
            public void handle(long now) {
                // Při prvním spuštění si jen uložíme aktuální čas a vyskočíme
                if (lastUpdate == 0) {
                    lastUpdate = now;
                    return;
                }

                // Výpočet času, který uběhl od posledního snímku (v sekundách)
                double deltaTime = (now - lastUpdate) / 1_000_000_000.0;

                // 1. Zde by se standardně mazalo staré plátno před novým vykreslením
                // Např.: gc.clearRect(0, 0, sirkaOkna, vyskaOkna);

                // 2. Projdeme všechny herní objekty a aktualizujeme jejich stav a vizuál
                for (GameObject obj : gameObjects) {
                    obj.update(deltaTime);
                    obj.render(gc);
                }

                lastUpdate = now;
            }
        };
    }

    public List<GameObject> getGameObjects() {
        return gameObjects;
    }

    // Settery na celou kolekci se u enginů často mažou, stačí add/remove,
    // ale pokud ho vyloženě chceš, zde je opravený:
    public void setGameObjects(List<GameObject> gameObjects) {
        if (gameObjects != null) {
            this.gameObjects = gameObjects;
        }
    }

    /**
     * Adds a GameObject to gameObjects list.
     * @param gameObject Object, which is supposed to be added.
     */
    public void addGameObject(GameObject gameObject){
        if (gameObject != null) {
            this.gameObjects.add(gameObject);
        }
    }

    /**
     * Removes a GameObject from gameObjects list.
     * @param gameObject Object, which is supposed to be removed.
     */
    public void removeGameObject(GameObject gameObject){
        if (gameObject != null) {
            this.gameObjects.remove(gameObject);
        }
    }

    /**
     * Starts a game loop.
     */
    public void startGame(){
        if (this.gameLoop != null) {
            this.gameLoop.start();
        }
    }

    /**
     * Resumes a game loop.
     */
    public void pauseGame(){
        if (this.gameLoop != null) {
            this.gameLoop.stop();
        }
    }
}