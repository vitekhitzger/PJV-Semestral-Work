package cz.cvut.fel.pjv.Controller;

/**
 * The main entry point for the application.
 * This class acts as a wrapper to launch the JavaFX application, avoiding
 * module-path issues that can occur when launching the Application class directly.
 */
public class GameLauncher {

    /**
     * The main method that starts the application.
     *
     * @param args Command line arguments passed to the application.
     */
    public static void main(String[] args) {
        Main.main(args);
    }
}