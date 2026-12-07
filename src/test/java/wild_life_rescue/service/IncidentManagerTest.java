package wild_life_rescue.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import wild_life_rescue.exception.DuplicateIncidentException;
import wild_life_rescue.exception.InvalidTeamInfoException;
import wild_life_rescue.exception.MissingEquipmentException;
import wild_life_rescue.exception.RescueSystemException;
import wild_life_rescue.model.*;

public class IncidentManagerTest {
    private IncidentManager manager;
    private Reporter reporter;

    // runs before every test, so each test starts with a fresh empty manager
    @BeforeEach
    void setUp() {
        manager = new IncidentManager();
        reporter = new Reporter("Sunil Fernando", "0771112223", "Public");
    }

    private RescueTeam makeTeam(String id, AnimalType type, String equipmentName, int maxIncidents)
            throws RescueSystemException {
        ArrayList<TeamMember> members = new ArrayList<>();
        members.add(new TeamMember("Member of " + id, "0771234567", "Leader"));
        ArrayList<AnimalType> types = new ArrayList<>();
        types.add(type);
        ArrayList<Equipment> equipment = new ArrayList<>();
        equipment.add(new Equipment("E" + id, equipmentName));
        RescueTeam team = new RescueTeam(id, members, types, new ArrayList<String>(), equipment, maxIncidents);
        return team;
    }

    @Test
    void reportIncident_createsIdsInOrderAndCalculatesPriority() throws RescueSystemException {
        RescueIncident first = manager.reportIncident(AnimalType.Bird, AnimalCondition.Injured,
                "Galle Road Colombo", 2, true, "climbing equipment", reporter);
        RescueIncident second = manager.reportIncident(AnimalType.Mammal, AnimalCondition.Trapped,
                "Old tree in Kandy", 1, false, "", reporter);

        assertEquals("INC001", first.getIncidentId());
        assertEquals("INC002", second.getIncidentId());
        assertEquals(90, first.getPriorityScore());
        assertEquals(PriorityLevel.Critical, first.getPriorityLevel());
        assertEquals(2, manager.getIncidents().size());
    }

    @Test
    void addIncident_duplicateIdThrowsDuplicateIncidentException() throws RescueSystemException {
        RescueIncident incident = manager.reportIncident(AnimalType.Bird, AnimalCondition.Injured,
                "Galle Road", 1, false, "", reporter);
        try {
            manager.addIncident(incident);
            fail("Adding the same incident again should have thrown an exception");
        } catch (DuplicateIncidentException e) {
            assertNotNull(e.getMessage());
            assertEquals(1, manager.getIncidents().size());
        }
    }

    @Test
    void addTeam_duplicateIdIsRejected() throws RescueSystemException {
        manager.addTeam(makeTeam("T001", AnimalType.Bird, "animal carrier", 2));
        try {
            manager.addTeam(makeTeam("T001", AnimalType.Mammal, "animal carrier", 2));
            fail("A duplicate team id should have thrown an exception");
        } catch (InvalidTeamInfoException e) {
            assertNotNull(e.getMessage());
            assertEquals(1, manager.getTeams().size());
        }
    }

    @Test
    void getPendingIncidents_mostUrgentFirst() throws RescueSystemException {
        manager.reportIncident(AnimalType.Mammal, AnimalCondition.Abandoned, "Peradeniya park", 1, false, "", reporter);
        manager.reportIncident(AnimalType.Bird, AnimalCondition.Injured, "Galle Road", 2, true, "", reporter);

        ArrayList<RescueIncident> pending = manager.getPendingIncidents();
        assertEquals(2, pending.size());
        assertEquals("INC002", pending.get(0).getIncidentId());
        assertEquals(PriorityLevel.Critical, pending.get(0).getPriorityLevel());
    }

    @Test
    void assignTeam_successfulAssignmentUpdatesIncidentAndTeam() throws RescueSystemException {
        manager.addTeam(makeTeam("T001", AnimalType.Bird, "climbing equipment", 2));
        manager.reportIncident(AnimalType.Bird, AnimalCondition.Injured, "Galle Road", 2, true,
                "climbing equipment", reporter);

        manager.assignTeam("INC001", "T001");

        RescueIncident incident = manager.findIncident("INC001");
        RescueTeam team = manager.findTeam("T001");
        assertEquals(IncidentStatus.Assigned, incident.getStatus());
        assertEquals("T001", incident.getAssignedTeamId());
        assertEquals(1, team.getCurrentWorkload());
    }

    @Test
    void assignTeam_missingEquipmentLeavesTheIncidentPending() throws RescueSystemException {
        manager.addTeam(makeTeam("T001", AnimalType.Bird, "animal carrier", 2));
        manager.reportIncident(AnimalType.Bird, AnimalCondition.Injured, "Galle Road", 2, true,
                "climbing equipment", reporter);
        try {
            manager.assignTeam("INC001", "T001");
            fail("A team without the equipment should have thrown an exception");
        } catch (MissingEquipmentException e) {
            RescueIncident incident = manager.findIncident("INC001");
            assertEquals(IncidentStatus.Assignment_Pending, incident.getStatus());
        }
    }

    @Test
    void assignTeam_wrongAnimalTypeIsRejected() throws RescueSystemException {
        manager.addTeam(makeTeam("T001", AnimalType.Reptile, "animal carrier", 2));
        manager.reportIncident(AnimalType.Bird, AnimalCondition.Injured, "Galle Road", 1, false, "", reporter);
        try {
            manager.assignTeam("INC001", "T001");
            fail("A team that cannot handle the animal should have thrown an exception");
        } catch (RescueSystemException e) {
            assertNotNull(e.getMessage());
        }
    }

    @Test
    void assignTeam_unknownIncidentIsRejected() throws RescueSystemException {
        manager.addTeam(makeTeam("T001", AnimalType.Bird, "animal carrier", 2));
        try {
            manager.assignTeam("INC999", "T001");
            fail("An unknown incident should have thrown an exception");
        } catch (RescueSystemException e) {
            assertNotNull(e.getMessage());
        }
    }

    @Test
    void completeIncident_freesTheTeamAndMarksCompleted() throws RescueSystemException {
        manager.addTeam(makeTeam("T001", AnimalType.Bird, "animal carrier", 1));
        manager.reportIncident(AnimalType.Bird, AnimalCondition.Injured, "Galle Road", 1, false, "", reporter);
        manager.assignTeam("INC001", "T001");

        manager.completeIncident("INC001");

        assertEquals(IncidentStatus.Completed, manager.findIncident("INC001").getStatus());
        assertEquals(0, manager.findTeam("T001").getCurrentWorkload());
        assertEquals(1, manager.getCompletedIncidents().size());
    }

    @Test
    void completeIncident_pendingIncidentCannotBeCompleted() throws RescueSystemException {
        manager.reportIncident(AnimalType.Bird, AnimalCondition.Injured, "Galle Road", 1, false, "", reporter);
        try {
            manager.completeIncident("INC001");
            fail("Only an assigned incident can be completed");
        } catch (RescueSystemException e) {
            assertNotNull(e.getMessage());
        }
    }
}