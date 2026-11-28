package wild_life_rescue.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import wild_life_rescue.exception.*;

public class RescueTeam {
    private String teamId;
    private List<TeamMember> members;
    private List<AnimalType> animalCategories;
    private List<String> skills;
    private List<Equipment> equipment;
    private TeamStatus status;
    private int maxSimultaneousIncidents;
    private List<String> activeIncidentIds = new ArrayList<>();

    public RescueTeam(String teamId, List<TeamMember> members, List<AnimalType> animalCategories,
                      List<String> skills, List<Equipment> equipment,
                      int maxSimultaneousIncidents) throws InvalidTeamInfoException{
    if(teamId == null || teamId.isBlank()){
        throw new InvalidTeamInfoException("Team ID cannot be null or blank");
    }
    if (members == null || members.isEmpty()) {
        throw new InvalidTeamInfoException("A team needs at least one member.");
    }
    if (maxSimultaneousIncidents < 1) {
        throw new InvalidTeamInfoException("Maximum simultaneous incidents must be at least 1.");
    }

    this.teamId = teamId.trim();
    this.members = new ArrayList<>(members);               // copy, so outside code can't change it
    this.animalCategories = new ArrayList<>(animalCategories);
    this.skills = new ArrayList<>(skills);
    this.equipment = new ArrayList<>(equipment);
    this.maxSimultaneousIncidents = maxSimultaneousIncidents;
    this.status = TeamStatus.Available;
    }



}