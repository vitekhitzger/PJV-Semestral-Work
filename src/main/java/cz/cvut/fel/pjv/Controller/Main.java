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
    private static HashSet<KeyCode> activeKeys = new HashSet<>();

    // Class level variables so loadLevel() method can access them
    private static int currentLevel = 1;
    private GameManager gameManager;
    private LevelManager levelManager;
    private LifeSupportManager lifeManager;
    private CraftingUI craftingUI;

    public static boolean isKeyPressed(KeyCode keyCode) {
        return activeKeys.contains(keyCode);
    }

    public static int getCurrentLevel() {
        return currentLevel;
    }

    private void setupLogging() {
        try (InputStream stream = getClass().getResourceAsStream("/config/logging.properties")) {
            if (stream != null) {
                LogManager.getLogManager().readConfiguration(stream);
                LOGGER.log(Level.INFO,"Logging configuration loaded successfully.");
            } else {
                LOGGER.log(Level.INFO,"logging.properties not found. Using default logging configuration.");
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

        // Initialize Crafting System and UI
        CraftingManager craftingManager = new CraftingManager();
        craftingUI = new CraftingUI(craftingManager, gameManager);
        craftingUI.setVisible(false); // Hidden by default

        // Setup Main Layout
        StackPane root = new StackPane();
        root.getChildren().addAll(canvas, craftingUI);
        Scene scene = new Scene(root, windowWidth, windowHeight);

        // Key interactions (Crafting, Repairing)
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
                        player.setWon(true); // Triggers win condition
                    } else {
                        System.out.println("Not enough resources to repair!");
                    }
                }
            }
        });

        scene.setOnKeyReleased(event -> activeKeys.remove(event.getCode()));

        // --- GAME STATE CALLBACKS ---

        // Handle Death (Restart current level)
        gameManager.setOnGameOverAction(() -> {
            LOGGER.info("Restarting level " + currentLevel);
            loadLevel(currentLevel);
        });

        // Handle Win (Load next level)
        gameManager.setOnLevelCompleteAction(() -> {
            currentLevel++;
            LOGGER.info("Proceeding to level " + currentLevel);
            loadLevel(currentLevel);
        });

        // Load the first level
        loadLevel(currentLevel);

        // Setup Stage
        primaryStage.setTitle("Astronaut na cizí planetě - Engine");
        primaryStage.setScene(scene);
        primaryStage.setFullScreen(true);
        primaryStage.setFullScreenExitHint("");
        primaryStage.show();
    }

    /**
     * Clears old data, stops threads, and loads a specific level file.
     */
    private void loadLevel(int levelNumber) {
        // 1. Cleanup old level data
        if (lifeManager != null) {
            lifeManager.cancel(); // Stop background thread
        }
        gameManager.getGameObjects().clear();
        activeKeys.clear();
        craftingUI.setVisible(false); // Hide UI if it was open

        // 2. Generate file path and load objects
        String path = "src/main/resources/levels/level" + levelNumber + ".txt";
        ArrayList<GameObject> loadedObjects = levelManager.loadLevel(path);

        // 3. Fallback if file does not exist (e.g. beat the game)
        if (loadedObjects.isEmpty()) {
            LOGGER.severe("Level " + levelNumber + " not found! Returning to Level 1.");
            currentLevel = 1;
            loadLevel(1);
            return; // Important: stop executing here!
        }

        // 4. Start new life support thread
        lifeManager = new LifeSupportManager(loadedObjects);
        lifeManager.start();

        // 5. Add new objects to game manager
        for(GameObject obj : loadedObjects) {
            gameManager.addGameObject(obj);
        }

        // 6. Restart the game loop
        gameManager.startGame();
        LOGGER.info("Level " + levelNumber + " fully loaded and started.");
    }

    public static void main(String[] args) {
        launch(args);
    }
}