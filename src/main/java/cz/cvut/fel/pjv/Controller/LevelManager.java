package cz.cvut.fel.pjv.Controller;

import cz.cvut.fel.pjv.Model.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Manages loading and parsing of game levels from text files.
 * Uses a hybrid format combining key-value metadata and an ASCII grid map.
 */
public class LevelManager {

    // The size of one grid tile in pixels (e.g., 50x50 pixels per character)
    private static final double TILE_SIZE = 50.0;

    /**
     * Loads a level from the specified file path and generates a list of GameObjects.
     * @param filePath The path to the level text file.
     * @return An ArrayList containing all instantiated GameObjects for the level.
     */
    public ArrayList<GameObject> loadLevel(String filePath) {
        ArrayList<GameObject> loadedObjects = new ArrayList<>();

        // Temporary variables to hold parsed metadata before creating the Player
        int loadedHp = 100; // Default values
        int loadedOxygen = 100;

        // State flag to determine if we are reading the grid map
        boolean isReadingMap = false;
        int currentRow = 0;

        try {
            File levelFile = new File(filePath);
            Scanner scanner = new Scanner(levelFile);

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();

                // Skip empty lines
                if (line.isEmpty()) {
                    continue;
                }

                // State switch: When we hit [MAPA], we change our reading logic
                if (line.equals("[MAPA]")) {
                    isReadingMap = true;
                    continue;
                }

                if (!isReadingMap) {
                    // --- PART 1: PARSING METADATA ---
                    // Ignore section headers like [PLAYER] or [LEVEL]
                    if (line.startsWith("[")) {
                        continue;
                    }

                    // Split the line by '=' to get key and value
                    String[] parts = line.split("=");
                    if (parts.length == 2) {
                        String key = parts[0].trim().toLowerCase();
                        String value = parts[1].trim();

                        switch (key) {
                            case "hp":
                                loadedHp = Integer.parseInt(value);
                                break;
                            case "oxygen":
                                loadedOxygen = Integer.parseInt(value);
                                break;
                            // You can add inventory parsing here later
                        }
                    }
                } else {
                    // --- PART 2: PARSING ASCII MAP ---
                    // Split the line by spaces (or read character by character)
                    String[] tiles = line.split(" ");

                    for (int currentCol = 0; currentCol < tiles.length; currentCol++) {
                        String tileChar = tiles[currentCol];

                        // Calculate exact pixel coordinates based on grid position
                        double xPos = currentCol * TILE_SIZE;
                        double yPos = currentRow * TILE_SIZE;

                        // Create specific objects based on the character
                        switch (tileChar) {
                            case "#":
                                // Note: Adjust constructors to match your specific classes!
                                loadedObjects.add(new Mountain(xPos, yPos, TILE_SIZE, TILE_SIZE, true, 1, null));
                                break;
                            case "P":
                                Player player = new Player(xPos, yPos, TILE_SIZE, TILE_SIZE, true, 2, null);
                                // Injecting the metadata we saved earlier!
                                // player.setHp(loadedHp);
                                // player.setOxygen(loadedOxygen);
                                loadedObjects.add(player);
                                break;
                            case "E":
                                loadedObjects.add(new Enemy(xPos, yPos, TILE_SIZE, TILE_SIZE, true, 3, null));
                                break;
                            case "M":
                                loadedObjects.add(new Item(xPos, yPos, TILE_SIZE, TILE_SIZE, true, 4, null, null)); // Microchip
                                break;
                            case ".":
                                // Empty space, do nothing
                                break;
                            default:
                                System.out.println("Unknown tile: " + tileChar);
                        }
                    }
                    currentRow++; // Move to the next Y coordinate line
                }
            }
            scanner.close();

        } catch (FileNotFoundException e) {
            System.err.println("Level file not found: " + filePath);
            e.printStackTrace();
        }

        return loadedObjects;
    }
}