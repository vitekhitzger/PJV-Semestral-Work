package cz.cvut.fel.pjv.Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Player class.
 * Focuses on testing the inventory management and vital status conditions.
 */
class PlayerTest {

    private Player player;

    @BeforeEach
    void setUp() {
        // Arrange (Common setup for all tests)
        player = new Player(100, 100);
    }

    @Test
    void hasItem_WithEnoughItemsInInventory_ReturnsTrue() {
        // Arrange
        player.setIronCount(10);

        // Act
        boolean hasEnoughIron = player.hasItem("Iron", 5);

        // Assert
        assertTrue(hasEnoughIron, "Method should return true when player has more than the requested amount.");
    }

    @Test
    void hasItem_WithNotEnoughItemsInInventory_ReturnsFalse() {
        // Arrange
        player.setEnginePartCount(1);

        // Act
        boolean hasEnoughParts = player.hasItem("Engine Part", 2);

        // Assert
        assertFalse(hasEnoughParts, "Method should return false when player has less than the requested amount.");
    }

    @Test
    void isDead_WhenHealthDropsToZero_ReturnsTrue() {
        // Arrange
        player.setCurrentHealth(0);
        player.setCurrentOxygen(100); // Oxygen is fine

        // Act
        boolean isDead = player.isDead();

        // Assert
        assertTrue(isDead, "Player should be considered dead when health is 0.");
    }

    @Test
    void isDead_WhenOxygenDropsToZero_ReturnsTrue() {
        // Arrange
        player.setCurrentHealth(100); // Health is fine
        player.setCurrentOxygen(0);

        // Act
        boolean isDead = player.isDead();

        // Assert
        assertTrue(isDead, "Player should be considered dead when oxygen is 0.");
    }
}