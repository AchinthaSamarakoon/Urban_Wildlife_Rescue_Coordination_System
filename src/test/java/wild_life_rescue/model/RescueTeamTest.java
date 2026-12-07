package wild_life_rescue.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import wild_life_rescue.exception.InvalidTeamInfoException;
import wild_life_rescue.exception.RescueSystemException;
import wild_life_rescue.exception.TeamUnavailableException;

public class RescueTeamTest {

    // a team that handles birds only, owns a "climbing equipment" item and takes up to maxIncidents incidents
    private RescueTeam makeTeam(int maxIncidents) throws RescueSystemException {
        ArrayList<TeamMember> members = new ArrayList<>();
        members.add(new TeamMember("Nimal Perera", "0771234567", "Leader"));
        ArrayList<AnimalType> types = new ArrayList<>();
        types.add(AnimalType.Bird);
        ArrayList<String> skills = new ArrayList<>();
        skills.add("climbing");
        ArrayList<Equipment> equipment = new ArrayList<>();
        equipment.add(new Equipment("E001", "climbing equipment"));
        RescueTeam team = new RescueTeam("T001", members, types, skills, equipment, maxIncidents);
        return team;
    }

    @Test
    void newTeam_isAvailableWithNoWorkload() throws RescueSystemException {
        RescueTeam team = makeTeam(2);
        assertEquals(TeamStatus.Available, team.getStatus());
        assertEquals(0, team.getCurrentWorkload());
        assertTrue(team.hasCapacity());
    }

    @Test
    void constructor_teamWithoutMembersIsRejected() {
        try {
            new RescueTeam("T009", new ArrayList<TeamMember>(), new ArrayList<AnimalType>(),
                    new ArrayList<String>(), new ArrayList<Equipment>(), 1);
            fail("A team without members should have thrown an exception");
        } catch (InvalidTeamInfoException e) {
            assertNotNull(e.getMessage());
        }
    }

    @Test
    void canHandle_onlyTheAnimalTypesOfTheTeam() throws RescueSystemException {
        RescueTeam team = makeTeam(2);
        assertTrue(team.canHandle(AnimalType.Bird));
        assertFalse(team.canHandle(AnimalType.Reptile));
    }

    @Test
    void hasEquipment_checksTheName() throws RescueSystemException {
        RescueTeam team = makeTeam(2);
        assertTrue(team.hasEquipment("climbing equipment"));
        assertFalse(team.hasEquipment("animal carrier"));
    }

    @Test
    void assignIncident_increasesWorkloadAndSetsStatusAssigned() throws RescueSystemException {
        RescueTeam team = makeTeam(2);
        team.assignIncident("INC001");
        assertEquals(1, team.getCurrentWorkload());
        assertEquals(TeamStatus.Assigned, team.getStatus());
    }

    @Test
    void assignIncident_whenFullThrowsTeamUnavailableException() throws RescueSystemException {
        RescueTeam team = makeTeam(1);
        team.assignIncident("INC001");
        try {
            team.assignIncident("INC002");
            fail("A full team should have thrown an exception");
        } catch (TeamUnavailableException e) {
            assertNotNull(e.getMessage());
        }
    }

    @Test
    void completeIncident_freesTheTeamAgain() throws RescueSystemException {
        RescueTeam team = makeTeam(1);
        team.assignIncident("INC001");
        team.completeIncident("INC001");
        assertEquals(0, team.getCurrentWorkload());
        assertEquals(TeamStatus.Available, team.getStatus());
    }

    @Test
    void toCsvFormat_hasSevenColumns() throws RescueSystemException {
        RescueTeam team = makeTeam(2);
        String line = team.toCsvFormat();
        String[] parts = line.split(",", -1);
        assertEquals(7, parts.length);
        assertEquals("T001", parts[0]);
        assertEquals("Bird", parts[2]);
        assertEquals("Available", parts[6]);
    }
}