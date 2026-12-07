package wild_life_rescue.service;

import org.junit.jupiter.api.Test;
import service.PriorityCalculator;
import wild_life_rescue.model.AnimalCondition;
import wild_life_rescue.model.PriorityLevel;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PriorityCalculatorTest {
    private PriorityCalculator calculator = new PriorityCalculator();

    @Test
    void conditionScore_matchesTheScoringTable() {
        assertEquals(30, calculator.conditionScore(AnimalCondition.Injured));
        assertEquals(25, calculator.conditionScore(AnimalCondition.Trapped));
        assertEquals(15, calculator.conditionScore(AnimalCondition.Abandoned));
    }

    @Test
    void dangerScore_isThirtyOnlyWhenInDanger() {
        assertEquals(30, calculator.dangerScore(true));
        assertEquals(0, calculator.dangerScore(false));
    }

    @Test
    void animalCountScore_usesTheThreeBands() {
        assertEquals(5, calculator.animalCountScore(1));
        assertEquals(10, calculator.animalCountScore(2));
        assertEquals(10, calculator.animalCountScore(4));
        assertEquals(20, calculator.animalCountScore(5));
    }

    @Test
    void locationScore_highMediumAndNone() {
        assertEquals(20, calculator.locationScore("Galle Road Colombo"));
        assertEquals(10, calculator.locationScore("Old tree in Kandy"));
        assertEquals(0, calculator.locationScore("Peradeniya park"));
    }

    @Test
    void finalPriorityLevel_checksEveryBoundary() {
        assertEquals(PriorityLevel.Critical, calculator.finalPriorityLevel(70));
        assertEquals(PriorityLevel.High, calculator.finalPriorityLevel(69));
        assertEquals(PriorityLevel.High, calculator.finalPriorityLevel(50));
        assertEquals(PriorityLevel.Medium, calculator.finalPriorityLevel(49));
        assertEquals(PriorityLevel.Medium, calculator.finalPriorityLevel(30));
        assertEquals(PriorityLevel.Low, calculator.finalPriorityLevel(29));
    }

    @Test
    void calculateScore_addsAllFourParts() {
        // Injured 30 + danger 30 + 2 animals 10 + road 20 = 90
        int score = calculator.calculateScore(AnimalCondition.Injured, true, 2, "Galle Road Colombo");
        assertEquals(90, score);
    }

    @Test
    void calculateScore_lowestPossibleCase() {
        // Abandoned 15 + no danger 0 + 1 animal 5 + no risky place 0 = 20
        int score = calculator.calculateScore(AnimalCondition.Abandoned, false, 1, "Peradeniya park");
        assertEquals(20, score);
    }
}