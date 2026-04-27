package cz.cvut.fel.pjv.Model;

import cz.cvut.fel.pjv.Controller.GameManager;
import cz.cvut.fel.pjv.Controller.LevelManager;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.HashSet;

public class Main extends Application {

    // Shared memory for currently pressed keys
    private static HashSet<KeyCode> activeKeys = new HashSet<>();

    /**
     * A public method that allows objects (e.g., Player) to query
     * whether a specific key is currently being pressed.
     * @param keyCode The key to check.
     * @return true if the key is pressed, false otherwise.
     */
    public static boolean isKeyPressed(KeyCode keyCode) {
        return activeKeys.contains(keyCode);
    }

    @Override
    public void start(Stage primaryStage) {
        // Set the basic window dimensions
        int windowWidth = 800;
        int windowHeight = 600;

        // Create the canvas and get its graphical context (the brush)
        Canvas canvas = new Canvas(windowWidth, windowHeight);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Create a root group (container) and add the canvas to it
        Group root = new Group();
        root.getChildren().add(canvas);

        // Create the scene (what takes place inside the window)
        Scene scene = new Scene(root, windowWidth, windowHeight);

        // --- INPUT HANDLING ---
        // When the user presses a key, add it to our active memory
        scene.setOnKeyPressed(event -> {
            activeKeys.add(event.getCode());
        });

        // When the user releases a key, remove it from memory
        scene.setOnKeyReleased(event -> {
            activeKeys.remove(event.getCode());
        });
        // ----------------------

        // Initialize the engine (LevelManager and GameManager)
        LevelManager levelManager = new LevelManager();
        // Adjust the file path based on where you store the level in resources
        ArrayList<GameObject> loadedObjects = levelManager.loadLevel("src/main/resources/levels/level1.txt");

        // Create the game brain and feed it the loaded objects
        GameManager gameManager = new GameManager(gc);
        for(GameObject obj : loadedObjects) {
            gameManager.addGameObject(obj);
        }

        // Set up the "stage" (the application window itself) and display it
        primaryStage.setTitle("Astronaut on an Alien Planet - Game Engine");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false); // Prevent the user from resizing the window, which would break rendering
        primaryStage.show();

        // Start the game loop
        gameManager.startGame();
    }

    /**
     * The main entry point of the program.
     * The launch() method is provided by JavaFX and handles starting the graphical environment.
     */
    public static void main(String[] args) {
        launch(args);
    }
}