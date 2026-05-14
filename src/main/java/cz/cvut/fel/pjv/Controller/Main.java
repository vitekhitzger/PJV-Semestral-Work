package cz.cvut.fel.pjv.Controller;

import cz.cvut.fel.pjv.Model.EscapeModule;
import cz.cvut.fel.pjv.Model.GameObject;
import cz.cvut.fel.pjv.Model.Player;
import cz.cvut.fel.pjv.View.CraftingUI;
import cz.cvut.fel.pjv.View.GameRenderer;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.logging.LogManager;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * The main Application class responsible for initializing the JavaFX environment,
 * setting up the primary stage, and wiring up the game components.
 */
public class Main extends Application {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());
    private static final HashSet<KeyCode> activeKeys = new HashSet<>();

    private static int currentLevel = 1;
    private GameManager gameManager;
    private LevelManager levelManager;
    private LifeSupportManager lifeManager;
    private CraftingUI craftingUI;

    /**
     * Checks if a specific key is currently being pressed by the user.
     *
     * @param keyCode The KeyCode to check.
     * @return True if the key is pressed, false otherwise.
     */
    public static boolean isKeyPressed(KeyCode keyCode) {
        return activeKeys.contains(keyCode);
    }

    /**
     * Retrieves the current level number.
     *
     * @return Integer representing the active level.
     */
    public static int getCurrentLevel() {
        return currentLevel;
    }

    /**
     * Loads the logging configuration file from resources.
     */
    private void setupLogging() {
        try (InputStream stream = getClass().getResourceAsStream("/config/logging.properties")) {
            if (stream != null) {
                LogManager.getLogManager().readConfiguration(stream);
                LOGGER.log(Level.INFO, "Logging configuration loaded successfully.");
            } else {
                LOGGER.log(Level.INFO, "logging.properties not found. Using default logging configuration.");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Could not load logging.properties file.", e);
        }
    }

    @Override
    public void start(Stage primaryStage) {
        setupLogging();
        LOGGER.info("Starting the game application...");

        Rectangle2D screenBounds = Screen.getPrimary().getBounds();
        double windowWidth = screenBounds.getWidth();
        double windowHeight = screenBounds.getHeight();

        Canvas canvas = new Canvas(windowWidth, windowHeight);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        GameRenderer renderer = new GameRenderer(gc);
        gameManager = new GameManager(renderer);
        levelManager = new LevelManager();

        CraftingManager craftingManager = new CraftingManager();
        craftingUI = new CraftingUI(craftingManager, gameManager);
        craftingUI.setVisible(false);

        StackPane root = new StackPane();
        root.getChildren().addAll(canvas, craftingUI);
        Scene scene = new Scene(root, windowWidth, windowHeight);

        // Input handling
        scene.setOnKeyPressed(event -> {
            activeKeys.add(event.getCode());

            // Open/Close Crafting Menu
            if (event.getCode() == KeyCode.C) {
                Player player = gameManager.getPlayer();

                if (player != null && player.getNearbyTerminal() != null) {
                    if (craftingUI.isVisible()) {
                        craftingUI.setVisible(false);
                        gameManager.startGame();
                    } else {
                        gameManager.pauseGame();
                        craftingUI.updateUI(player);
                        craftingUI.setVisible(true);
                    }
                }
            }

            // Fix Escape Module
            if (event.getCode() == KeyCode.F) {
                Player player = gameManager.getPlayer();
                if (player != null && player.getNearbyEscapeModule() != null) {
                    EscapeModule module = (EscapeModule) player.getNearbyEscapeModule();

                    if (player.hasItem(module.getRequiredItemName(), module.getRequiredItemAmount())) {
                        player.setWon(true);
                    } else {
                        LOGGER.log(Level.INFO, "Player tried to repair module without sufficient resources.");
                    }
                }
            }
        });

        scene.setOnKeyReleased(event -> activeKeys.remove(event.getCode()));

        // Callbacks for game loop
        gameManager.setOnGameOverAction(() -> {
            LOGGER.info("Restarting level " + currentLevel);
            loadLevel(currentLevel);
        });

        gameManager.setOnLevelCompleteAction(() -> {
            currentLevel++;
            LOGGER.info("Proceeding to level " + currentLevel);
            loadLevel(currentLevel);
        });

        loadLevel(currentLevel);

        primaryStage.setTitle("Astronaut na cizí planetě - Engine");
        primaryStage.setScene(scene);
        primaryStage.setFullScreen(true);
        primaryStage.setFullScreenExitHint("");
        primaryStage.show();
    }

    /**
     * Clears old data, stops threads, and loads a specific level file.
     *
     * @param levelNumber The identifier for the level to be loaded.
     */
    private void loadLevel(int levelNumber) {
        // Cleanup old level data to avoid memory leaks
        if (lifeManager != null) {
            lifeManager.cancel();
        }
        gameManager.getGameObjects().clear();
        activeKeys.clear();
        craftingUI.setVisible(false);

        String path = "src/main/resources/levels/level" + levelNumber + ".txt";
        ArrayList<GameObject> loadedObjects = levelManager.loadLevel(path);

        // Fallback if file does not exist (e.g. beat the game)
        if (loadedObjects.isEmpty()) {
            LOGGER.severe("Level " + levelNumber + " not found! Returning to Level 1.");
            currentLevel = 1;
            loadLevel(1);
            return;
        }

        lifeManager = new LifeSupportManager(loadedObjects);
        lifeManager.start();

        for (GameObject obj : loadedObjects) {
            gameManager.addGameObject(obj);
        }

        gameManager.startGame();
        LOGGER.info("Level " + levelNumber + " fully loaded and started.");

    }

    public static void main(String[] args) {
        launch(args);
    }
}