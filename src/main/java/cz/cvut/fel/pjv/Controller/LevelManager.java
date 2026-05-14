package cz.cvut.fel.pjv.Controller;

import cz.cvut.fel.pjv.Model.*;
import cz.cvut.fel.pjv.Model.ores.CopperOre;
import cz.cvut.fel.pjv.Model.ores.IronOre;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Responsible for loading levels from text files and parsing them into
 * physical game objects on the map.
 */
public class LevelManager {

    private static final Logger logger = Logger.getLogger(LevelManager.class.getName());

    /**
     * Reads a level configuration file and instantiates the corresponding GameObjects.
     * Parses oxygen levels, winning requirements, and physical entities based on text symbols.
     *
     * @param filePath The path to the level configuration file.
     * @return An ArrayList containing all GameObjects parsed from the level file.
     */
    public ArrayList<GameObject> loadLevel(String filePath) {
        ArrayList<GameObject> loadedObjects = new ArrayList<>();
        int tileSize = 50;
        int row = 0;
        int loadedOxygen = 100;

        String winItem = "Engine Part";
        int winAmount = 1;

        logger.log(Level.INFO, "Starting to load level from file: {0}", filePath);

        try (Scanner scanner = new Scanner(new File(filePath))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;

                // Parsing amount of starting oxygen
                if (line.startsWith("OXYGEN=")) {
                    try {
                        loadedOxygen = Integer.parseInt(line.split("=")[1]);
                        logger.log(Level.FINE, "Loaded starting oxygen value: {0}", loadedOxygen);
                    } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                        logger.log(Level.WARNING, "Failed to parse OXYGEN value. Using default: {0}", loadedOxygen);
                    }
                    continue;
                }

                // Parsing required winning item (Format: WIN_REQ=ItemName:Amount)
                if (line.startsWith("WIN_REQ=")) {
                    try {
                        String[] parts = line.split("=")[1].split(":");
                        if (parts.length == 2) {
                            winItem = parts[0];
                            winAmount = Integer.parseInt(parts[1]);
                            logger.log(Level.FINE, "Win requirement loaded: {0}x {1}", new Object[]{winAmount, winItem});
                        }
                    } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                        logger.log(Level.WARNING, "Failed to parse WIN_REQ value. Using default: {0}x {1}", new Object[]{winAmount, winItem});
                    }
                    continue;
                }

                // Parse map symbols
                String[] symbols = line.split(" ");
                for (int col = 0; col < symbols.length; col++) {
                    int x = col * tileSize;
                    int y = row * tileSize;
                    String symbol = symbols[col];

                    switch (symbol) {
                        case "P" -> {
                            Player p = new Player(x, y);
                            p.setMaxOxygen(loadedOxygen);
                            p.setCurrentOxygen(loadedOxygen);
                            loadedObjects.add(p);
                            logger.log(Level.FINE, "Player spawned at ({0}, {1}) with {2} O2", new Object[]{x, y, loadedOxygen});
                        }
                        case "R" -> {
                            EscapeModule module = new EscapeModule(x, y);
                            module.setRequirement(winItem, winAmount);
                            loadedObjects.add(module);
                            logger.log(Level.FINEST, "EscapeModule added at ({0}, {1})", new Object[]{x, y});
                        }
                        case "#" -> loadedObjects.add(new Mountain(x, y));
                        case "E" -> loadedObjects.add(new Enemy(x, y));
                        case "I" -> loadedObjects.add(new IronOre(x, y));
                        case "C" -> loadedObjects.add(new CopperOre(x, y));
                        case "A" -> loadedObjects.add(new AITerminal(x, y));
                        default -> { /* Ignore unknown or empty symbols (.) */ }
                    }
                }
                row++;
            }
            logger.log(Level.INFO, "Level loaded successfully. Total objects: {0}", loadedObjects.size());

        } catch (FileNotFoundException e) {
            logger.log(Level.SEVERE, "File not found: " + filePath, e);
        }

        return loadedObjects;
    }
}