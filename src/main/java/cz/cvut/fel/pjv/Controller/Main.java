package cz.cvut.fel.pjv.Controller;

import cz.cvut.fel.pjv.Model.EscapeModule;
import cz.cvut.fel.pjv.Model.GameObject;
import cz.cvut.fel.pjv.Model.Player;
import cz.cvut.fel.pjv.View.CraftingUI; // Naše nová třída pro menu
import cz.cvut.fel.pjv.View.GameRenderer;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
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

    public static boolean isKeyPressed(KeyCode keyCode) {
        return activeKeys.contains(keyCode);
    }

    private void setupLogging() {
        try (InputStream stream = getClass().getResourceAsStream("/config/logging.properties")) {
            if (stream != null) {
                LogManager.getLogManager().readConfiguration(stream);
                LOGGER.info("Logging configuration loaded successfully.");
            } else {
                LOGGER.warning("logging.properties not found. Using default logging configuration.");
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
        GameManager gameManager = new GameManager(renderer);

        // --- NOVÉ: INICIALIZACE CRAFTING SYSTÉMU A UI ---
        CraftingManager craftingManager = new CraftingManager();
        CraftingUI craftingUI = new CraftingUI(craftingManager, gameManager);
        craftingUI.setVisible(false); // Na začátku je menu skryté

        // Sestavení grafického stromu (UI musí být nad plátnem!)
        StackPane root = new StackPane();
        root.getChildren().addAll(canvas, craftingUI);
        Scene scene = new Scene(root, windowWidth, windowHeight);

        //
        scene.setOnKeyPressed(event -> {
            activeKeys.add(event.getCode());

            // Interacting with crafting
            if (event.getCode() == KeyCode.C) {
                Player player = gameManager.getPlayer();

                if (player != null && player.getNearbyTerminal() != null) {
                    if (craftingUI.isVisible()) {
                        // Zavřít menu a pokračovat ve hře
                        craftingUI.setVisible(false);
                        gameManager.startGame();
                    } else {
                        // Zapauzovat hru, aktualizovat inventář v menu a zobrazit ho
                        gameManager.pauseGame();
                        craftingUI.updateUI(player);
                        craftingUI.setVisible(true);
                    }
                }
            }

            // Fixing Module with "F" key (Winning interaction)
            if (event.getCode() == KeyCode.F) {
                Player player = gameManager.getPlayer();
                if (player != null && player.getNearbyEscapeModule() != null) {
                    EscapeModule module = (EscapeModule) player.getNearbyEscapeModule();

                    if (player.hasItem(module.getRequiredItemName(), module.getRequiredItemAmount())) {
                        player.setWon(true);
                    } else {
                        System.out.println("Nemáš dostatek surovin na opravu!");
                    }
                }
            }
        });

        scene.setOnKeyReleased(event -> activeKeys.remove(event.getCode()));

        LevelManager levelManager = new LevelManager();

        LOGGER.fine("Loading level 1...");
        ArrayList<GameObject> loadedObjects = levelManager.loadLevel("src/main/resources/levels/level1.txt");

        LifeSupportManager lifeManager = new LifeSupportManager(loadedObjects);
        lifeManager.start();

        for(GameObject obj : loadedObjects) {
            gameManager.addGameObject(obj);
        }

        primaryStage.setTitle("Astronaut na cizí planetě - Engine");
        primaryStage.setScene(scene);
        primaryStage.setFullScreen(true);
        primaryStage.setFullScreenExitHint("");
        primaryStage.show();

        gameManager.startGame();
        LOGGER.info("Game started successfully.");
    }

    public static void main(String[] args) {
        launch(args);
    }
}