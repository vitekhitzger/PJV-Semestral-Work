package cz.cvut.fel.pjv.Controller;

import cz.cvut.fel.pjv.Model.Player;
import cz.cvut.fel.pjv.Model.Recipe;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manages the crafting system, holds the list of available recipes,
 * and processes the crafting logic.
 */
public class CraftingManager {

    private static final Logger logger = Logger.getLogger(CraftingManager.class.getName());
    private List<Recipe> availableRecipes;

    public CraftingManager() {
        availableRecipes = new ArrayList<>();
        initializeRecipes();
    }

    /**
     * Fills the manager with all recipes available in the game.
     */
    private void initializeRecipes() {
        availableRecipes.add(new Recipe("Electronic Circuit", 1, 1, 0, 0));
        availableRecipes.add(new Recipe("Battery", 1, 2, 0, 0));
        availableRecipes.add(new Recipe("Engine Part", 4, 0, 1, 0));
        availableRecipes.add(new Recipe("Navigation Chip", 0, 2, 2, 0));
        availableRecipes.add(new Recipe("Fuel Cell", 2, 0, 0, 1));
    }

    public List<Recipe> getAvailableRecipes() {
        return availableRecipes;
    }

    /**
     * Checks if the player has enough resources to craft the given recipe.
     */
    public boolean canCraft(Player player, Recipe recipe) {
        return player.getIronCount() >= recipe.getIronCost() &&
                player.getCopperCount() >= recipe.getCopperCost() &&
                player.getCircuitCount() >= recipe.getCircuitCost() &&
                player.getBatteryCount() >= recipe.getBatteryCost();
    }

    /**
     * Attempts to craft an item. If successful, deducts resources and adds the item.
     * * @return true if crafted successfully, false otherwise.
     */
    public boolean craftItem(Player player, Recipe recipe) {
        if (canCraft(player, recipe)) {
            player.setIronCount(player.getIronCount() - recipe.getIronCost());
            player.setCopperCount(player.getCopperCount() - recipe.getCopperCost());
            player.setCircuitCount(player.getCircuitCount() - recipe.getCircuitCost());
            player.setBatteryCount(player.getBatteryCount() - recipe.getBatteryCost());

            switch (recipe.getItemName()) {
                case "Electronic Circuit":
                    player.setCircuitCount(player.getCircuitCount() + 1);
                    break;
                case "Battery":
                    player.setBatteryCount(player.getBatteryCount() + 1);
                    break;
                case "Engine Part":
                    player.setEnginePartCount(player.getEnginePartCount() + 1);
                    break;
                case "Navigation Chip":
                    player.setNavChipCount(player.getNavChipCount() + 1);
                    break;
                case "Fuel Cell":
                    player.setFuelCellCount(player.getFuelCellCount() + 1);
                    break;
            }

            logger.log(Level.INFO, "Successfully crafted: " + recipe.getItemName());
            return true;
        }

        logger.log(Level.WARNING, "Not enough resources to craft: " + recipe.getItemName());
        return false;
    }
}