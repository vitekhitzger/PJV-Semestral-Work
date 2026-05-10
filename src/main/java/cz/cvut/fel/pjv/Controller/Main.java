package cz.cvut.fel.pjv.Controller;

import cz.cvut.fel.pjv.Model.GameObject;
import cz.cvut.fel.pjv.View.GameRenderer;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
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

    /**
     * Checks if a specific key is currently being pressed.
     *
     * @param keyCode The KeyCode to check.
     * @return true if the key is pressed, false otherwise.
     */
    public static boolean isKeyPressed(KeyCode keyCode) {
        return activeKeys.contains(keyCode);
    }

    /**
     * Initializes the logging configuration from the logging.properties file.
     */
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

    /**
     * The main entry point for all JavaFX applications.
     *
     * @param primaryStage The primary stage for this application, onto which
     *                     the application scene can be set.
     */
    @Override
    public void start(Stage primaryStage) {
        setupLogging();
        LOGGER.info("Starting the game application...");

        // 1. Zjistíme rozlišení primárního monitoru
        Rectangle2D screenBounds = Screen.getPrimary().getBounds();
        double windowWidth = screenBounds.getWidth();
        double windowHeight = screenBounds.getHeight();

        // 2. Vytvoříme plátno přesně na míru obrazovce
        Canvas canvas = new Canvas(windowWidth, windowHeight);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        Group root = new Group();
        root.getChildren().add(canvas);
        Scene scene = new Scene(root, windowWidth, windowHeight);

//        int windowWidth = 800;
//        int windowHeight = 600;
//
//        Canvas canvas = new Canvas(windowWidth, windowHeight);
//        GraphicsContext gc = canvas.getGraphicsContext2D();
//
//        Group root = new Group();
//        root.getChildren().add(canvas);
//        Scene scene = new Scene(root, windowWidth, windowHeight);

        scene.setOnKeyPressed(event -> activeKeys.add(event.getCode()));
        scene.setOnKeyReleased(event -> activeKeys.remove(event.getCode()));

        GameRenderer renderer = new GameRenderer(gc);
        GameManager gameManager = new GameManager(renderer);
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

    /**
     * Standard main method to launch the JavaFX application.
     *
     * @param args Command line arguments.
     */
    public static void main(String[] args) {
        launch(args);
    }
}