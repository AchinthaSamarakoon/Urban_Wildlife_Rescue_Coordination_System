package wild_life_rescue.service;

import org.junit.jupiter.api.Test;
import service.Validator;
import wild_life_rescue.exception.RescueSystemException;
import wild_life_rescue.model.AnimalCondition;
import wild_life_rescue.model.AnimalType;

import static org.junit.jupiter.api.Assertions.*;

public class ValidatorTest {

    @Test
    void textValidator_removesExtraSpaces() throws RescueSystemException {
        String result = Validator.textValidator("  Nimal  ", "Name");
        assertEquals("Nimal", result);
    }

    @Test
    void textValidator_emptyTextIsRejected() {
        try {
            Validator.textValidator("   ", "Name");
            fail("An empty text should have thrown an exception");
        } catch (RescueSystemException e) {
            assertNotNull(e.getMessage());
        }
    }

    @Test
    void locationValidator_validLocationIsAccepted() throws RescueSystemException {
        String result = Validator.locationValidator(" Galle Road ");
        assertEquals("Galle Road", result);
    }

    @Test
    void locationValidator_emptyLocationIsRejected() {
        try {
            Validator.locationValidator("");
            fail("A missing location should have thrown an exception");
        } catch (RescueSystemException e) {
            assertNotNull(e.getMessage());
        }
    }

    @Test
    void intvalidator_validNumberIsAccepted() throws RescueSystemException {
        int result = Validator.intvalidator(" 3 ", "Number of animals");
        assertEquals(3, result);
    }

    @Test
    void intvalidator_lettersAreRejected() {
        try {
            Validator.intvalidator("abc", "Number of animals");
            fail("Letters should have thrown an exception");
        } catch (RescueSystemException e) {
            assertNotNull(e.getMessage());
        }
    }

    @Test
    void intvalidator_zeroIsRejected() {
        try {
            Validator.intvalidator("0", "Number of animals");
            fail("Zero should have thrown an exception");
        } catch (RescueSystemException e) {
            assertNotNull(e.getMessage());
        }
    }

    @Test
    void polarValidator_yesGivesTrueAndNoGivesFalse() throws RescueSystemException {
        boolean yes = Validator.polarValidator("Yes");
        boolean no = Validator.polarValidator("NO");
        assertTrue(yes);
        assertFalse(no);
    }

    @Test
    void polarValidator_otherAnswerIsRejected() {
        try {
            Validator.polarValidator("maybe");
            fail("An answer other than yes or no should have thrown an exception");
        } catch (RescueSystemException e) {
            assertNotNull(e.getMessage());
        }
    }

    @Test
    void animalTypeValidator_ignoresCapitalLetters() throws RescueSystemException {
        AnimalType result = Validator.animalTypeValidator("bIrD");
        assertEquals(AnimalType.Bird, result);
    }

    @Test
    void animalTypeValidator_unknownAnimalIsRejected() {
        try {
            Validator.animalTypeValidator("Dragon");
            fail("An unknown animal type should have thrown an exception");
        } catch (RescueSystemException e) {
            assertNotNull(e.getMessage());
        }
    }

    @Test
    void animalConditionValidator_validAndInvalid() throws RescueSystemException {
        AnimalCondition result = Validator.animalConditionValidator("trapped");
        assertEquals(AnimalCondition.Trapped, result);
        try {
            Validator.animalConditionValidator("sleepy");
            fail("An unknown condition should have thrown an exception");
        } catch (RescueSystemException e) {
            assertNotNull(e.getMessage());
        }
    }
}