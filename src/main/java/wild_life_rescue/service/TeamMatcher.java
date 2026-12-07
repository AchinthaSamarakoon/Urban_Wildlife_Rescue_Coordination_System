package wild_life_rescue.service;

import java.util.ArrayList;
import wild_life_rescue.exception.*;
import wild_life_rescue.model.*;


// Finds the rescue teams that suit an incident and assigns one of them.
// Matching factors from the brief (Section 4): animal type, required skills,
// required equipment, team availability and current workload.
public class TeamMatcher {

    //check whether the team has the required skill for incident returns true or false
    public boolean hasSkill(RescueTeam team, String requiredSkill) {
        if (requiredSkill == null || requiredSkill.isBlank()) {
            return true;
        }
        ArrayList<String> skills = team.getSkills();
        for (int i = 0; i < skills.size(); i++) {
            if (skills.get(i).equalsIgnoreCase(requiredSkill.trim())) {
                return true;
            }
        }
        return false;
    }



    //check whether the team has the required equipments returns true or false
    public boolean hasRequiredEquipment(RescueTeam team, String requiredEquipment) {
        if (requiredEquipment == null || requiredEquipment.isBlank()) {
            return true;
        }
        boolean found = team.hasEquipment(requiredEquipment.trim());
        if (found) {
            return true;
        } else {
            return false;
        }
    }


    //check whether the team is currently available or not returns true or false
    public boolean isAvailable(RescueTeam team) {
        TeamStatus status = team.getStatus();
        if (status == TeamStatus.Unavailable) {
            return false;
        }
        boolean hasRoom = team.hasCapacity();
        if (hasRoom) {
            return true;
        } else {
            return false;
        }
    }


    //depends on the above method's output this method decides whether its suitable to give the team the incident
    //considering all the outputs from the above methods
    public boolean isSuitable(RescueTeam team, AnimalType type, String requiredSkill, String requiredEquipment) {
        boolean canHandleAnimal = team.canHandle(type);
        if (!canHandleAnimal) {
            return false;
        }
        boolean hasTheSkill = hasSkill(team, requiredSkill);
        if (!hasTheSkill) {
            return false;
        }
        boolean hasTheEquipment = hasRequiredEquipment(team, requiredEquipment);
        if (!hasTheEquipment) {
            return false;
        }
        boolean available = isAvailable(team);
        if (!available) {
            return false;
        }
        return true;
    }


    //out of those qualified teams and sort them according to how busy they are (least busy first)
    //returns a list of those teams
    public ArrayList<RescueTeam> findSuitableTeams(ArrayList<RescueTeam> allTeams, AnimalType type,
            String requiredSkill, String requiredEquipment) {
        ArrayList<RescueTeam> suitable = new ArrayList<>();
        for (int i = 0; i < allTeams.size(); i++) {
            RescueTeam team = allTeams.get(i);
            boolean isSuitableTeam = isSuitable(team, type, requiredSkill, requiredEquipment);
            if (isSuitableTeam) {
                suitable.add(team);
            }
        }
        // selection sort: each round, move the team with the lowest workload to the front
        for (int i = 0; i < suitable.size() - 1; i++) {
            int lowest = i;
            for (int j = i + 1; j < suitable.size(); j++) {
                int workloadJ = suitable.get(j).getCurrentWorkload();
                int workloadLowest = suitable.get(lowest).getCurrentWorkload();
                if (workloadJ < workloadLowest) {
                    lowest = j;
                }
            }
            RescueTeam temp = suitable.get(i);
            suitable.set(i, suitable.get(lowest));
            suitable.set(lowest, temp);
        }
        return suitable;
    }


    //assigns team  to a incident after a final validation
    public void assignTeam(RescueTeam team, String incidentId, String requiredEquipment)
        throws MissingEquipmentException, TeamUnavailableException {
        boolean hasTheEquipment = hasRequiredEquipment(team, requiredEquipment);
        if (!hasTheEquipment) {
            throw new MissingEquipmentException("Team " + team.getTeamId()
                    + " does not have the required equipment: " + requiredEquipment);
        }
        team.assignIncident(incidentId);
    }


}
