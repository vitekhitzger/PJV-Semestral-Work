package cz.cvut.fel.pjv;

import java.util.ArrayList;

public class GameManager {

    ArrayList<GameObject> gameObjects;

    public GameManager() {
        this.gameObjects = null;
    }

    public ArrayList<GameObject> getGameObjects() {
        return gameObjects;
    }

    public void setGameObjects(ArrayList<GameObject> gameObjects) {
        this.gameObjects = gameObjects;
    }

    /**
     * Adds the GameObject item to the gameObjects list.
     * @param gameObject The GameObject item, which is supposed to be added.
     */
    public void addGameObject(GameObject gameObject){}

    /**
     * Removes the GameObject item from the gameObjects list.
     * @param gameObject The GameObject item, which is supposed to be removed.
     */
    public void removeGameObject(GameObject gameObject){}

    public void startGame(){}

    public void pauseGame(){}
}
