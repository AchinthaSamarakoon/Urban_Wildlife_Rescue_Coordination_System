package wild_life_rescue.service;

import java.util.ArrayList;
import wild_life_rescue.exception.*;
import wild_life_rescue.model.*;


// Finds the rescue teams that suit an incident and assigns one of them.
// Matching factors from the brief (Section 4): animal type, required skills,
// required equipment, team availability and current workload.
public class TeamMatcher {

    //check whether the team has the required skill for incidentand returns true and false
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


}
