package wild_life_rescue.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import wild_life_rescue.exception.*;

public class RescueTeam {
    private String teamId;
    private ArrayList<TeamMember> members;
    private ArrayList<AnimalType> animalCategories;
    private ArrayList<String> skills;
    private ArrayList<Equipment> equipment;
    private TeamStatus status;
    private int maxSimultaneousIncidents;
    private ArrayList<String> activeIncidentIds = new ArrayList<>();


    public RescueTeam(String teamId, List<TeamMember> members, List<AnimalType> animalCategories,
                      List<String> skills, List<Equipment> equipment,
                      int maxSimultaneousIncidents) throws InvalidTeamInfoException{
    if(teamId == null || teamId.isBlank()){
        throw new InvalidTeamInfoException("Team ID cannot be null or blank");
    }
    if (members == null || members.size()==0) {
        throw new InvalidTeamInfoException("A team needs at least one member.");
    }
    if (animalCategories == null || animalCategories.size() == 0) {
        throw new InvalidTeamInfoException("A team needs at least one animal category.");
    }
    if (maxSimultaneousIncidents < 1) {
        throw new InvalidTeamInfoException("Maximum simultaneous incidents must be at least 1.");
    }
    if (skills == null) {
        skills = new ArrayList<>();
    }
    if (equipment == null) {
        equipment = new ArrayList<>();
    }

    this.teamId = teamId.trim();
    this.members = new ArrayList<>(members);               // copy, so outside code can't change it
    this.animalCategories = new ArrayList<>(animalCategories);
    this.skills = new ArrayList<>(skills);
    this.equipment = new ArrayList<>(equipment);
    this.maxSimultaneousIncidents = maxSimultaneousIncidents;
    this.status = TeamStatus.Available;
    this.activeIncidentIds = new ArrayList<>();
    }

    public String getTeamId(){
        return teamId;
    }

    public TeamStatus getStatus(){
        return status;
    }

    public ArrayList<TeamMember> getMembers(){
        return members;
    }

    public ArrayList<AnimalType> getAnimalCategories(){
        return animalCategories;
    }

    public ArrayList<String> getSkills(){
        return skills;
    }

    public ArrayList<Equipment> getEquipment(){
        return equipment;
    }

    public int getMaxSimultaneousIncidents(){
        return maxSimultaneousIncidents;
    }

    public int getCurrentWorkload(){
        return activeIncidentIds.size();
    }

    //checks whether current team is suitable for the incident and returns true or false
    public boolean canHandle(AnimalType type){
        return animalCategories.contains(type);
    }



}