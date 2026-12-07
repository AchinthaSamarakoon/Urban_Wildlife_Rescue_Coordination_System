package wild_life_rescue.model;

import org.junit.jupiter.api.Test;
import wild_life_rescue.exception.InvalidAnimalTypeException;
import wild_life_rescue.exception.InvalidPriorityException;
import wild_life_rescue.exception.MissingLocationException;
import wild_life_rescue.exception.RescueSystemException;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class RescueIncidentTest {

    // builds a normal incident so each test only has to change what it is testing
    private RescueIncident makeIncident(String id, String location) throws RescueSystemException {
        Reporter reporter = new Reporter("Sunil Fernando", "0771112223", "Public");
        RescueIncident incident = new RescueIncident(id, new Animal(AnimalType.Bird), AnimalCondition.Injured,
                location, 2, true, "climbing equipment", reporter);
        return incident;
    }

    @Test
    void newIncident_startsAsPending() throws RescueSystemException {
        RescueIncident incident = makeIncident("INC001", "Galle Road");
        assertEquals(IncidentStatus.Assignment_Pending, incident.getStatus());
        assertEquals("INC001", incident.getIncidentId());
        assertNotNull(incident.getReportedAt());
    }

    @Test
    void constructor_missingLocationThrowsMissingLocationException() {
        try {
            makeIncident("INC001", "  ");
            fail("A blank location should have thrown an exception");
        } catch (MissingLocationException e) {
            assertNotNull(e.getMessage());
        } catch (RescueSystemException e) {
            fail("Wrong exception type: " + e.getClass().getSimpleName());
        }
    }

    @Test
    void constructor_zeroAnimalsThrowsInvalidPriorityException() {
        Reporter reporter = new Reporter("Sunil", "0771112223", "Public");
        try {
            new RescueIncident("INC001", new Animal(AnimalType.Bird), AnimalCondition.Injured,
                    "Galle Road", 0, true, "", reporter);
            fail("Zero animals should have thrown an exception");
        } catch (InvalidPriorityException e) {
            assertNotNull(e.getMessage());
        } catch (RescueSystemException e) {
            fail("Wrong exception type: " + e.getClass().getSimpleName());
        }
    }

    @Test
    void animal_nullTypeThrowsInvalidAnimalTypeException() {
        try {
            new Animal(null);
            fail("A null animal type should have thrown an exception");
        } catch (InvalidAnimalTypeException e) {
            assertNotNull(e.getMessage());
        }
    }

    @Test
    void compareTo_criticalComesBeforeLowEvenWithLowerScore() throws RescueSystemException {
        RescueIncident critical = makeIncident("INC001", "Galle Road");
        critical.setPriority(70, PriorityLevel.Critical);
        RescueIncident low = makeIncident("INC002", "Park");
        low.setPriority(99, PriorityLevel.Low);

        int result = critical.compareTo(low);
        assertTrue(result < 0, "the critical incident should come first");
    }

    @Test
    void compareTo_sameLevelHigherScoreComesFirst() throws RescueSystemException {
        RescueIncident higher = makeIncident("INC001", "Galle Road");
        higher.setPriority(90, PriorityLevel.Critical);
        RescueIncident lower = makeIncident("INC002", "Galle Road");
        lower.setPriority(75, PriorityLevel.Critical);

        int result = higher.compareTo(lower);
        assertTrue(result < 0, "the higher score should come first");
    }

    @Test
    void compareTo_sameLevelAndScoreEarlierReportComesFirst() throws RescueSystemException {
        RescueIncident earlier = makeIncident("INC001", "Galle Road");
        earlier.setPriority(80, PriorityLevel.Critical);
        earlier.setReportedAt(LocalDateTime.of(2026, 12, 1, 9, 0));
        RescueIncident later = makeIncident("INC002", "Galle Road");
        later.setPriority(80, PriorityLevel.Critical);
        later.setReportedAt(LocalDateTime.of(2026, 12, 1, 10, 0));

        int result = earlier.compareTo(later);
        assertTrue(result < 0, "the earlier report should come first");
    }

    @Test
    void setPriority_zeroScoreIsRejected() throws RescueSystemException {
        RescueIncident incident = makeIncident("INC001", "Galle Road");
        try {
            incident.setPriority(0, PriorityLevel.Low);
            fail("A score of 0 should have thrown an exception");
        } catch (InvalidPriorityException e) {
            assertNotNull(e.getMessage());
        }
    }

    @Test
    void toCsvFormat_hasFifteenColumnsAndStartsWithTheId() throws RescueSystemException {
        RescueIncident incident = makeIncident("INC001", "Galle Road");
        incident.setPriority(90, PriorityLevel.Critical);

        String line = incident.toCsvFormat();
        String[] parts = line.split(",", -1);
        assertEquals(15, parts.length);
        assertEquals("INC001", parts[0]);
        assertEquals("Bird", parts[1]);
        assertEquals("Critical", parts[11]);
    }
}