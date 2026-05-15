package cz.cvut.fel.pjv.Controller;

import cz.cvut.fel.pjv.Model.Player;
import cz.cvut.fel.pjv.Model.Recipe;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the CraftingManager class.
 * Tests the logic of resource verification and the crafting process itself.
 */
class CraftingManagerTest {

    private CraftingManager craftingManager;
    private Player testPlayer;
    private Recipe testRecipe;

    @BeforeEach
    void setUp() {
        // Arrange (Common setup for all tests)
        craftingManager = new CraftingManager();
        testPlayer = new Player(0, 0);
        // Custom recipe: Requires 2 Iron, 1 Copper, 0 Circuit, 0 Battery
        testRecipe = new Recipe("Test Item", 2, 1, 0, 0);
    }

    @Test
    void canCraft_WithSufficientResources_ReturnsTrue() {
        // Arrange
        testPlayer.setIronCount(5);
        testPlayer.setCopperCount(2);

        // Act
        boolean result = craftingManager.canCraft(testPlayer, testRecipe);

        // Assert
        assertTrue(result, "Player should be able to craft the item with sufficient resources.");
    }

    @Test
    void canCraft_WithInsufficientResources_ReturnsFalse() {
        // Arrange
        testPlayer.setIronCount(1); // Not enough iron (needs 2)
        testPlayer.setCopperCount(5);

        // Act
        boolean result = craftingManager.canCraft(testPlayer, testRecipe);

        // Assert
        assertFalse(result, "Player should NOT be able to craft the item with insufficient iron.");
    }

    @Test
    void craftItem_WithSufficientResources_DeductsResourcesAndReturnsTrue() {
        // Arrange
        testPlayer.setIronCount(2);
        testPlayer.setCopperCount(1);

        // Act
        boolean success = craftingManager.craftItem(testPlayer, testRecipe);

        // Assert
        assertTrue(success, "Crafting should be successful.");
        assertEquals(0, testPlayer.getIronCount(), "Iron should be completely depleted.");
        assertEquals(0, testPlayer.getCopperCount(), "Copper should be completely depleted.");
    }
}