package wild_life_rescue.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import wild_life_rescue.exception.MissingEquipmentException;
import wild_life_rescue.exception.RescueSystemException;
import wild_life_rescue.model.*;

public class TeamMatcherTest {
    private TeamMatcher matcher = new TeamMatcher();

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
    void findSuitableTeams_leavesOutTheWrongAnimalType() throws RescueSystemException {
        ArrayList<RescueTeam> teams = new ArrayList<>();
        teams.add(makeTeam("T001", AnimalType.Bird, "animal carrier", 2));
        teams.add(makeTeam("T002", AnimalType.Reptile, "animal carrier", 2));

        ArrayList<RescueTeam> found = matcher.findSuitableTeams(teams, AnimalType.Bird, "", "");
        assertEquals(1, found.size());
        assertEquals("T001", found.get(0).getTeamId());
    }

    @Test
    void findSuitableTeams_leavesOutTeamsWithoutTheEquipment() throws RescueSystemException {
        ArrayList<RescueTeam> teams = new ArrayList<>();
        teams.add(makeTeam("T001", AnimalType.Bird, "climbing equipment", 2));
        teams.add(makeTeam("T002", AnimalType.Bird, "animal carrier", 2));

        ArrayList<RescueTeam> found = matcher.findSuitableTeams(teams, AnimalType.Bird, "", "climbing equipment");
        assertEquals(1, found.size());
        assertEquals("T001", found.get(0).getTeamId());
    }

    @Test
    void findSuitableTeams_leavesOutFullTeams() throws RescueSystemException {
        RescueTeam full = makeTeam("T001", AnimalType.Bird, "animal carrier", 1);
        full.assignIncident("INC001");
        ArrayList<RescueTeam> teams = new ArrayList<>();
        teams.add(full);

        ArrayList<RescueTeam> found = matcher.findSuitableTeams(teams, AnimalType.Bird, "", "");
        assertEquals(0, found.size());
    }

    @Test
    void findSuitableTeams_leavesOutUnavailableTeams() throws RescueSystemException {
        RescueTeam team = makeTeam("T001", AnimalType.Bird, "animal carrier", 2);
        team.setStatus(TeamStatus.Unavailable);
        ArrayList<RescueTeam> teams = new ArrayList<>();
        teams.add(team);

        ArrayList<RescueTeam> found = matcher.findSuitableTeams(teams, AnimalType.Bird, "", "");
        assertEquals(0, found.size());
    }

    @Test
    void findSuitableTeams_leastBusyTeamComesFirst() throws RescueSystemException {
        RescueTeam busy = makeTeam("T001", AnimalType.Bird, "animal carrier", 3);
        busy.assignIncident("INC001");
        busy.assignIncident("INC002");
        RescueTeam free = makeTeam("T002", AnimalType.Bird, "animal carrier", 3);
        ArrayList<RescueTeam> teams = new ArrayList<>();
        teams.add(busy);
        teams.add(free);

        ArrayList<RescueTeam> found = matcher.findSuitableTeams(teams, AnimalType.Bird, "", "");
        assertEquals(2, found.size());
        assertEquals("T002", found.get(0).getTeamId());
    }

    @Test
    void assignTeam_missingEquipmentThrowsMissingEquipmentException() throws RescueSystemException {
        RescueTeam team = makeTeam("T001", AnimalType.Bird, "animal carrier", 2);
        try {
            matcher.assignTeam(team, "INC001", "climbing equipment");
            fail("A team without the equipment should have thrown an exception");
        } catch (MissingEquipmentException e) {
            assertNotNull(e.getMessage());
            assertEquals(0, team.getCurrentWorkload());
        }
    }

    @Test
    void assignTeam_withTheEquipmentAssignsTheIncident() throws RescueSystemException {
        RescueTeam team = makeTeam("T001", AnimalType.Bird, "climbing equipment", 2);
        matcher.assignTeam(team, "INC001", "climbing equipment");
        assertEquals(1, team.getCurrentWorkload());
    }
}