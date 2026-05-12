package cz.cvut.fel.pjv.View;

import cz.cvut.fel.pjv.Model.*;
import cz.cvut.fel.pjv.Model.Items.Iron;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles the drawing and visual representation of all game objects
 * onto the JavaFX Canvas.
 */
public class GameRenderer {

    private static final Logger LOGGER = Logger.getLogger(GameRenderer.class.getName());

    private GraphicsContext gc;

    private Image playerImg;
    private Image escapeModuleImg;
    private Image enemyImg;
    private Image ironImg;
    private Image mountainImg;
    private Image backgroundImg;
    private Image copperOreImg;
    private Image ironOreImg;
    private Image aiCraftingImg;
    private HUDManager hudManager;

    private static final double BASE_WIDTH = 1920.0;
    private static final double BASE_HEIGHT = 1080.0;

    /**
     * Constructs the GameRenderer and pre-loads all necessary graphical assets.
     *
     * @param gc The GraphicsContext of the Canvas to draw upon.
     */
    public GameRenderer(GraphicsContext gc) {
        this.gc = gc;
        LOGGER.fine("Initializing GameRenderer and loading textures...");

        try {
            playerImg = new Image(getClass().getResourceAsStream("/textures/astronaut.png"));
            escapeModuleImg = new Image(getClass().getResourceAsStream("/textures/escapeModule.png"));
            mountainImg = new Image(getClass().getResourceAsStream("/textures/mountain.png"));
            backgroundImg = new Image(getClass().getResourceAsStream("/textures/background.png"));
            enemyImg = new Image(getClass().getResourceAsStream("/textures/enemy.png"));
            copperOreImg = new Image(getClass().getResourceAsStream("/textures/copperOre.png"));
            ironOreImg = new Image(getClass().getResourceAsStream("/textures/ironOre.png"));
            aiCraftingImg = new Image(getClass().getResourceAsStream("/textures/aiTerminal.png"));
            // ironImg = new Image(getClass().getResourceAsStream("/iron.png"));
            LOGGER.fine("Textures loaded successfully.");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to load one or more textures.", e);
        }

        hudManager = new HUDManager();
    }

    /**
     * Renders the current state of the game, including the background,
     * all game objects, and the Head-Up Display (HUD).
     *
     * @param objects The list of game objects to render.
     */
    public void render(List<GameObject> objects) {

        double canvasWidth = gc.getCanvas().getWidth();
        double canvasHeight = gc.getCanvas().getHeight();

        double scaleX = canvasWidth / BASE_WIDTH;
        double scaleY = canvasHeight / BASE_HEIGHT;

        double scale = Math.min(scaleX, scaleY);

        double offsetX = (canvasWidth - (BASE_WIDTH * scale)) / 2.0;
        double offsetY = (canvasHeight - (BASE_HEIGHT * scale)) / 2.0;

        gc.clearRect(0, 0, canvasWidth, canvasHeight);

        gc.save();

        gc.translate(offsetX, offsetY);
        gc.scale(scale, scale);

        gc.drawImage(backgroundImg, 0, 0, BASE_WIDTH, BASE_HEIGHT);

        Player foundPlayer = null;

        for (GameObject obj : objects) {
            double x = obj.getCoordinateX();
            double y = obj.getCoordinateY();

            switch (obj.getClass().getSimpleName()) {
                case "Player":
                    gc.drawImage(playerImg, x, y, 35, 50);
                    foundPlayer = (Player) obj;
                    break;

                case "Enemy":
                    gc.drawImage(enemyImg, x, y, 50, 70);
                    break;

                case "Iron":
                    gc.drawImage(ironImg, x, y, 50, 50);
                    break;

                case "Mountain":
                    gc.drawImage(mountainImg, x, y, 70, 70);
                    break;

                case "EscapeModule":
                    gc.drawImage(escapeModuleImg, x, y, 100, 100);
                    break;

                case "IronOre":
                    gc.drawImage(ironOreImg, x, y, 50, 50);
                    break;

                case "CopperOre":
                    gc.drawImage(copperOreImg, x, y, 50, 50);
                    break;

                case "AiTerminal":
                    gc.drawImage(aiCraftingImg, x, y, 70, 70);
                    break;
            }

//            if (obj instanceof Player) {
//                gc.drawImage(playerImg, x, y, 35, 50);
//                foundPlayer = (Player) obj;
//            }
//            else if (obj instanceof Enemy) {
//                gc.drawImage(enemyImg, x, y, 50, 70);
//            }
//            else if (obj instanceof Iron) {
//                gc.drawImage(ironImg, x, y, 50, 50);
//            }
//            else if (obj instanceof Mountain) {
//                gc.drawImage(mountainImg, x, y, 70, 70);
//            }
//            else if (obj instanceof EscapeModule) {
//                gc.drawImage(escapeModuleImg, x, y, 100, 100);
//            }
        }

        if (foundPlayer != null) {
            hudManager.render(gc, foundPlayer);
        }

        gc.restore();
    }
}