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
    private final List<Recipe> availableRecipes;

    /**
     * Constructs the CraftingManager and initializes the available recipes.
     */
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

    /**
     * Retrieves the list of all available crafting recipes.
     *
     * @return A list of {@link Recipe} objects.
     */
    public List<Recipe> getAvailableRecipes() {
        return availableRecipes;
    }

    /**
     * Checks if the player has enough resources in their inventory to craft the given recipe.
     *
     * @param player The player attempting to craft.
     * @param recipe The recipe to be crafted.
     * @return True if the player has sufficient resources, false otherwise.
     */
    public boolean canCraft(Player player, Recipe recipe) {
        if (player == null || recipe == null) return false;

        return player.getIronCount() >= recipe.getIronCost() &&
                player.getCopperCount() >= recipe.getCopperCost() &&
                player.getCircuitCount() >= recipe.getCircuitCost() &&
                player.getBatteryCount() >= recipe.getBatteryCost();
    }

    /**
     * Attempts to craft an item. If successful, deducts resources from the player's inventory
     * and adds the crafted item.
     * * @param player The player crafting the item.
     * @param recipe The recipe of the item to be crafted.
     * @return True if crafted successfully, false if resources are insufficient.
     */
    public boolean craftItem(Player player, Recipe recipe) {
        if (canCraft(player, recipe)) {
            // Deduct resources
            player.setIronCount(player.getIronCount() - recipe.getIronCost());
            player.setCopperCount(player.getCopperCount() - recipe.getCopperCost());
            player.setCircuitCount(player.getCircuitCount() - recipe.getCircuitCost());
            player.setBatteryCount(player.getBatteryCount() - recipe.getBatteryCost());

            // Add crafted item
            switch (recipe.getItemName()) {
                case "Electronic Circuit" -> player.setCircuitCount(player.getCircuitCount() + 1);
                case "Battery"            -> player.setBatteryCount(player.getBatteryCount() + 1);
                case "Engine Part"        -> player.setEnginePartCount(player.getEnginePartCount() + 1);
                case "Navigation Chip"    -> player.setNavChipCount(player.getNavChipCount() + 1);
                case "Fuel Cell"          -> player.setFuelCellCount(player.getFuelCellCount() + 1);
                default -> logger.log(Level.WARNING, "Unknown item crafted: {0}", recipe.getItemName());
            }

            logger.log(Level.INFO, "Successfully crafted: {0}", recipe.getItemName());
            return true;
        }

        logger.log(Level.WARNING, "Not enough resources to craft: {0}", recipe.getItemName());
        return false;
    }
}