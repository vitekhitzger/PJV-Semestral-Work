package cz.cvut.fel.pjv.View;

import cz.cvut.fel.pjv.Model.*;
import cz.cvut.fel.pjv.Model.Items.Iron;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import java.util.List;

public class GameRenderer {
    private GraphicsContext gc;

    // Proměnné pro naše obrázky
    private Image playerImg;
    private Image escapeModuleImg;
    private Image enemyImg;
    private Image ironImg;
    private Image mountainImg;
    private Image backgroundImg;
    private HUDManager hudManager;

    public GameRenderer(GraphicsContext gc) {
        this.gc = gc;

    try {
        playerImg = new Image(getClass().getResourceAsStream("/textures/astronaut.png"));
        escapeModuleImg = new Image(getClass().getResourceAsStream("/textures/escapeModule.png"));
        mountainImg = new Image(getClass().getResourceAsStream("/textures/mountain.png"));
        backgroundImg = new Image(getClass().getResourceAsStream("/textures/background.png"));
        enemyImg = new Image(getClass().getResourceAsStream("/textures/enemy.png"));
        // ironImg = new Image(getClass().getResourceAsStream("/iron.png"));
    } catch (Exception e) {
        e.printStackTrace();
    }
        hudManager = new HUDManager();
    }

    /**
     * Tato metoda se volá 60x za vteřinu z GameManageru.
     */
    public void render(List<GameObject> objects) {

        // 1. Nejprve si zjistíme aktuální rozměry okna a vypočítáme lupu
//        double currentWidth = gc.getCanvas().getWidth();
//        double currentHeight = gc.getCanvas().getHeight();
//
//        double scaleX = currentWidth / 800.0;
//        double scaleY = currentHeight / 600.0;
//
//        double uniformScale = Math.min(scaleX, scaleY);
//
//        gc.save();
//        gc.scale(uniformScale, uniformScale);

        gc.drawImage(backgroundImg, 0, 0, 800, 600);

        Player foundPlayer = null;

        for (GameObject obj : objects) {

            double x = obj.getCoordinateX();
            double y = obj.getCoordinateY();

            if (obj instanceof Player) {
                gc.drawImage(playerImg, x, y, 35, 50);
                foundPlayer = (Player) obj;
            }
            else if (obj instanceof Enemy) {
                gc.drawImage(enemyImg, x, y, 45, 60);
            }
            else if (obj instanceof Iron) {
                gc.drawImage(ironImg, x, y, 50, 50);
            }
            else if (obj instanceof Mountain) {
                gc.drawImage(mountainImg, x, y, 70, 70);
            }
            else if (obj instanceof EscapeModule) {
                gc.drawImage(escapeModuleImg, x, y, 100, 100);
            }
        }

        if (foundPlayer != null) {
            hudManager.render(gc, foundPlayer);
        }

        // gc.restore();
    }
}
