package cz.cvut.fel.pjv.Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Enemy class.
 * Tests mathematical operations, specifically the Pythagorean distance calculation.
 */
class EnemyTest {

    private Enemy enemy;

    @BeforeEach
    void setUp() {
        // Arrange - Place enemy at the origin point [0, 0]
        enemy = new Enemy(0, 0);
    }

    @Test
    void getDistanceTo_CalculatesCorrectPythagoreanDistance() {
        // Arrange
        // Enemy is at [0, 0] and its dimensions are 50x50, so its center is [25, 25]
        // We place the player at [0, 100]. Player dimensions are 35x50, so its center is [17.5, 125]
        Player dummyPlayer = new Player(0, 100);

        // Calculate expected mathematical distance between centers:
        // a = 25 - 17.5 = 7.5
        // b = 25 - 125 = -100
        // c = sqrt((7.5 * 7.5) + (-100 * -100)) = sqrt(56.25 + 10000) = sqrt(10056.25)
        double expectedDistance = Math.sqrt(10056.25);

        // Act
        // Note: getDistanceTo must be at least package-private (default) or protected for this to work
        double calculatedDistance = enemy.getDistanceTo(dummyPlayer);

        // Assert
        // The third parameter is the delta (tolerance) for double precision comparisons
        assertEquals(expectedDistance, calculatedDistance, 0.001, "The distance calculation using Pythagorean theorem is incorrect.");
    }
}