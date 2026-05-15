package cz.cvut.fel.pjv.Controller;

import cz.cvut.fel.pjv.Model.GameObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the LevelManager class.
 * Tests edge cases and error handling during file parsing.
 */
class LevelManagerTest {

    private LevelManager levelManager;

    @BeforeEach
    void setUp() {
        // Arrange
        levelManager = new LevelManager();
    }

    @Test
    void loadLevel_WithNonExistentFile_ReturnsEmptyListAndDoesNotCrash() {
        // Arrange
        String fakePath = "src/main/resources/levels/this_file_does_not_exist.txt";

        // Act
        ArrayList<GameObject> loadedObjects = levelManager.loadLevel(fakePath);

        // Assert
        assertNotNull(loadedObjects, "The returned list should not be null to prevent NullPointerException.");
        assertTrue(loadedObjects.isEmpty(), "The returned list should be empty when the file is not found.");
    }
}