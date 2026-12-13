
package wildlife;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import wildlife.exception.InvalidPriorityDataException;
import wildlife.model.AnimalCondition;
import wildlife.model.AnimalFactory;
import wildlife.model.PriorityLevel;
import wildlife.model.RescueIncident;
import wildlife.service.PriorityCalculator;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for PriorityCalculator (Brief Section 3 & UC02).
 */
public class PriorityCalculatorTest {
    private PriorityCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PriorityCalculator();
    }

    @Test
    void testPriorityBandBoundaries() {
        assertEquals(PriorityLevel.LOW, calculator.classify(24));
        assertEquals(PriorityLevel.MEDIUM, calculator.classify(25));
        assertEquals(PriorityLevel.MEDIUM, calculator.classify(49));
        assertEquals(PriorityLevel.HIGH, calculator.classify(50));
        assertEquals(PriorityLevel.HIGH, calculator.classify(74));
        assertEquals(PriorityLevel.CRITICAL, calculator.classify(75));
    }

    @Test
    void testCriticalAndLowIncidentScoring() throws Exception {
        // Injured(35) + Danger(30) + 1 animal(5) + Highway(15) = 85 -> CRITICAL
        RescueIncident critical = new RescueIncident(
                AnimalFactory.createAnimal("Bird", "Barn Owl"), AnimalCondition.INJURED,
                "Main Highway Overpass", 1, true, Collections.emptyList(), "077-1111111");
        int score = calculator.calculateScore(critical);
        assertEquals(85, score);
        assertEquals(PriorityLevel.CRITICAL, calculator.classify(score));
        assertEquals(score, calculator.calculateScoreConcurrently(critical));

        // Displaced(10) + No Danger(0) + 1 animal(5) + Park(5) = 20 -> LOW
        RescueIncident low = new RescueIncident(
                AnimalFactory.createAnimal("Mammal", "Mongoose"), AnimalCondition.DISPLACED,
                "City Park Garden", 1, false, Collections.emptyList(), "077-2222222");
        assertEquals(20, calculator.calculateScore(low));
        assertEquals(PriorityLevel.LOW, calculator.classify(20));
    }

    @Test
    void testInvalidPriorityDataThrowsException() {
        assertThrows(InvalidPriorityDataException.class, () -> AnimalCondition.fromString("Unknown"));
        assertThrows(InvalidPriorityDataException.class, () -> calculator.scoreAnimalCount(0));
        assertThrows(InvalidPriorityDataException.class, () -> calculator.scoreLocationRisk("   "));
    }
}