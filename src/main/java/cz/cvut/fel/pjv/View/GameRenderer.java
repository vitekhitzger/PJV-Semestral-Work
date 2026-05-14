package cz.cvut.fel.pjv.View;

import cz.cvut.fel.pjv.Model.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles the drawing and visual representation of all game objects
 * onto the JavaFX Canvas, scaling them according to the physical resolution.
 */
public class GameRenderer {

    private static final Logger LOGGER = Logger.getLogger(GameRenderer.class.getName());

    private final GraphicsContext gc;

    private Image playerImg;
    private Image escapeModuleImg;
    private Image enemyImg;
    private Image mountainImg;
    private Image backgroundImg;
    private Image copperOreImg;
    private Image ironOreImg;
    private Image aiCraftingImg;
    private final HUDManager hudManager;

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
            LOGGER.log(Level.FINE, "Textures loaded successfully.");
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

        if (backgroundImg != null) {
            gc.drawImage(backgroundImg, 0, 0, BASE_WIDTH, BASE_HEIGHT);
        }

        Player foundPlayer = null;

        for (GameObject obj : objects) {
            double x = obj.getCoordinateX();
            double y = obj.getCoordinateY();

            // Null checks are vital here. If an image failed to load, drawImage throws NPE.
            switch (obj.getClass().getSimpleName()) {
                case "Player" -> {
                    if (playerImg != null) gc.drawImage(playerImg, x, y, 35, 50);
                    foundPlayer = (Player) obj;
                }
                case "Enemy" -> {
                    if (enemyImg != null) gc.drawImage(enemyImg, x, y, 50, 70);
                }
                case "Mountain" -> {
                    if (mountainImg != null) gc.drawImage(mountainImg, x, y, 70, 70);
                }
                case "EscapeModule" -> {
                    if (escapeModuleImg != null) gc.drawImage(escapeModuleImg, x, y, 100, 100);
                }
                case "IronOre" -> {
                    if (ironOreImg != null) gc.drawImage(ironOreImg, x, y, 50, 50);
                }
                case "CopperOre" -> {
                    if (copperOreImg != null) gc.drawImage(copperOreImg, x, y, 50, 50);
                }
                case "AITerminal" -> {
                    if (aiCraftingImg != null) gc.drawImage(aiCraftingImg, x, y, 70, 70);
                }
            }
        }

        if (foundPlayer != null) {
            hudManager.render(gc, foundPlayer);
        }

        gc.restore();
    }
}