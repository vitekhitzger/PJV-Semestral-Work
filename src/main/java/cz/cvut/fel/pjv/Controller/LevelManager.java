package cz.cvut.fel.pjv.Controller;

import cz.cvut.fel.pjv.Model.*;
// import cz.cvut.fel.pjv.Model.Items.Iron;
import cz.cvut.fel.pjv.Model.Items.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LevelManager {

    private static final Logger logger = Logger.getLogger(LevelManager.class.getName());

    public ArrayList<GameObject> loadLevel(String filePath) {
        ArrayList<GameObject> loadedObjects = new ArrayList<>();
        int tileSize = 50;
        int row = 0;
        int loadedOxygen = 100;

        logger.log(Level.INFO, "Starting to load level from file: " + filePath);

        try {
            File file = new File(filePath);
            Scanner scanner = new Scanner(file);

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();

                if (line.isEmpty()) continue;

                if (line.startsWith("OXYGEN=")) {
                    String[] parts = line.split("=");
                    loadedOxygen = Integer.parseInt(parts[1]);
                    continue;
                }

                String[] symbols = line.split(" ");
                for (int col = 0; col < symbols.length; col++) {
                    int x = col * tileSize;
                    int y = row * tileSize;
                    String symbol = symbols[col];

                    if (symbol.equals("#")) {
                        loadedObjects.add(new Mountain(x, y));
                        logger.log(Level.FINE, "Mountain symbol found at position (" + x + ", " + y + ")");
                    } else if (symbol.equals("P")) {
                        Player p = new Player(x, y);
                        p.setCurrentOxygen(loadedOxygen);
                        p.setMaxOxygen(loadedOxygen);

                        // TIP: Pokud se v těžších levelech snižuje i MAXIMÁLNÍ kapacita lahve,
                        // nezapomeň si v Playerovi vytvořit metodu setMaxOxygen a zavolat ji tu taky:
                        // p.setMaxOxygen(loadedOxygen);

                        loadedObjects.add(p);
                        logger.log(Level.FINE, "Player spawned at position (" + x + ", " + y + ") with " + loadedOxygen + " O2");
                    } else if (symbol.equals("E")) {
                        //loadedObjects.add(new Enemy(x, y));
                        logger.log(Level.FINE, "Enemy symbol found at position (" + x + ", " + y + ")");
                    } else if (symbol.equals("I")) {
                        loadedObjects.add(new Iron(x, y));
                        logger.log(Level.FINE, "Iron item added at position (" + x + ", " + y + ")");
                    } else if (symbol.equals("R")) {
                        loadedObjects.add(new EscapeModule(x, y));
                        logger.log(Level.FINE, "EscapeModule added at position (" + x + ", " + y + ")");
                    }
                }
                row++;
            }
            scanner.close();
            logger.log(Level.INFO, "Level loaded successfully. Total objects: " + loadedObjects.size());

        } catch (FileNotFoundException e) {
            logger.log(Level.SEVERE, "File not found: " + filePath, e);
        }

        return loadedObjects;
    }
}