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
 * physical game objects.
 */
public class LevelManager {

    private static final Logger logger = Logger.getLogger(LevelManager.class.getName());

    /**
     * Reads a level configuration file and instantiates the corresponding GameObjects.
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

        try {
            File file = new File(filePath);
            Scanner scanner = new Scanner(file);

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();

                if (line.isEmpty()) continue;

                // Parsing amount of oxygen left
                if (line.startsWith("OXYGEN=")) {
                    String[] parts = line.split("=");
                    loadedOxygen = Integer.parseInt(parts[1]);
                    logger.log(Level.FINE, "Loaded starting oxygen value: {0}", loadedOxygen);
                    continue;
                }

                // Parsing required winning item
                if (line.startsWith("WIN_REQ=")) {
                    // Rozřízne řádek podle "=" a pak druhou část podle ":"
                    String[] parts = line.split("=")[1].split(":");
                    winItem = parts[0];
                    winAmount = Integer.parseInt(parts[1]);
                    logger.log(Level.FINE, "Win requirement loaded: " + winAmount + "x " + winItem);
                    continue;
                }

                String[] symbols = line.split(" ");
                for (int col = 0; col < symbols.length; col++) {
                    int x = col * tileSize;
                    int y = row * tileSize;
                    String symbol = symbols[col];

                    switch (symbol) {
                        case "P":
                            Player p = new Player(x, y);
                            p.setMaxOxygen(loadedOxygen);
                            p.setCurrentOxygen(loadedOxygen);
                            loadedObjects.add(p);
                            logger.log(Level.FINE, "Player spawned at position ({0}, {1}) with {2} O2", new Object[]{x, y, loadedOxygen});
                            break;

                        case "R":
                            loadedObjects.add(new EscapeModule(x, y));
                            logger.log(Level.FINEST, "EscapeModule added at position ({0}, {1})", new Object[]{x, y});
                            EscapeModule module = new EscapeModule(x, y);
                            module.setRequirement(winItem, winAmount);
                            logger.log(Level.FINEST, "Winning requirement added: {0}, {1}", new Object[]{winItem, winAmount});
                            break;

                        case "#":
                            loadedObjects.add(new Mountain(x, y));
                            logger.log(Level.FINEST, "Mountain symbol found at position ({0}, {1})", new Object[]{x, y});
                            break;

                        case "E":
                            loadedObjects.add(new Enemy(x, y));
                            logger.log(Level.FINEST, "Enemy symbol found at position ({0}, {1})", new Object[]{x, y});
                            break;

                        case "I":
                            loadedObjects.add(new IronOre(x, y));
                            logger.log(Level.FINEST, "Iron ore added at position ({0}, {1})", new Object[]{x, y});
                            break;

                        case "C":
                            loadedObjects.add(new CopperOre(x, y));
                            logger.log(Level.FINEST, "Copper ore added at position ({0}, {1})", new Object[]{x, y});
                            break;

                        case "A":
                            loadedObjects.add(new AITerminal(x, y));
                            logger.log(Level.FINEST, "AiTerminal added at position ({0}, {1})", new Object[]{x, y});

                        default:
                            break;
                    }

                }
                row++;
            }
            scanner.close();
            logger.log(Level.INFO, "Level loaded successfully. Total objects: {0}", loadedObjects.size());

        } catch (FileNotFoundException e) {
            logger.log(Level.SEVERE, "File not found: " + filePath, e);
        }

        return loadedObjects;
    }
}