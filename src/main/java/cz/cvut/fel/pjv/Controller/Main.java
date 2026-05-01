package cz.cvut.fel.pjv.Controller;

import cz.cvut.fel.pjv.Model.GameObject;
import cz.cvut.fel.pjv.View.GameRenderer;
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

    private static HashSet<KeyCode> activeKeys = new HashSet<>();

    public static boolean isKeyPressed(KeyCode keyCode) {
        return activeKeys.contains(keyCode);
    }

    @Override
    public void start(Stage primaryStage) {

        int windowWidth = 800;
        int windowHeight = 600;

        Canvas canvas = new Canvas(windowWidth, windowHeight);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        Group root = new Group();
        root.getChildren().add(canvas);
        Scene scene = new Scene(root, windowWidth, windowHeight);

        // canvas.widthProperty().bind(scene.widthProperty());
        // canvas.heightProperty().bind(scene.heightProperty());

        scene.setOnKeyPressed(event -> activeKeys.add(event.getCode()));
        scene.setOnKeyReleased(event -> activeKeys.remove(event.getCode()));

        GameRenderer renderer = new GameRenderer(gc);

        GameManager gameManager = new GameManager(renderer);

        LevelManager levelManager = new LevelManager();
        ArrayList<GameObject> loadedObjects = levelManager.loadLevel("src/main/resources/levels/level1.txt");
        gameManager.setLoggingEnabled(true);

        LifeSupportManager lifeManager = new LifeSupportManager(loadedObjects);
        Thread supportThread = new Thread(lifeManager);

        supportThread.setDaemon(true);
        supportThread.start();

        // Naplnění GameManageru načtenými objekty
        for(GameObject obj : loadedObjects) {
            gameManager.addGameObject(obj);
        }

        primaryStage.setTitle("Astronaut na cizí planetě - Engine");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        gameManager.startGame();
    }

    public static void main(String[] args) {
        launch(args);
    }
}