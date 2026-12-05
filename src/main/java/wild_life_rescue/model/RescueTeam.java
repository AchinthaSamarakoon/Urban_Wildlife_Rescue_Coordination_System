package wild_life_rescue.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import wild_life_rescue.exception.*;

public class RescueTeam implements CsvSerializable{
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


    //checks whether the team has the needed equipments for the incident
    public boolean hasEquipment(String requiredName){
        for(int i=0;i<equipment.size();i++){
            if(equipment.get(i).matchesName(requiredName)){
                return true;
            }
        }
        return false;
    }
    //checks whether the team has the capacity for another job
    public boolean hasCapacity(){
        return activeIncidentIds.size()<maxSimultaneousIncidents;
    }

    //validates whether the team is valid to get the incident by calling the hasCapacity method and assign the incident to the team by updating the needed details
    public void assignIncident(String incidentId) throws TeamUnavailableException{
        if(status==TeamStatus.Unavailable || !hasCapacity()){
            throw new TeamUnavailableException("Team" + teamId + "cannot take another incident");
        }
        activeIncidentIds.add(incidentId);
        status=TeamStatus.Assigned;
    }
    //updates the needed data after the completion of a job
    public void completeIncident(String incidentId){
        activeIncidentIds.remove(incidentId);
        if(activeIncidentIds.size()==0 && status==TeamStatus.Assigned){
            status=TeamStatus.Available;
        }
    }
    public void setStatus(TeamStatus status){
        if(status!=null){
            this.status = status;
        }
    }




    //makes the  formated text to save into the csv
    // teamId,members,animalCategories,skills,equipment,maxIncidents,status
    // members are  name|contact|role  and equipment is  id|name  (each item separated by ;)
    @Override
    public String toCsvFormat() {
        String memberText = "";
        for (int i = 0; i < members.size(); i++) {
            if (i > 0) {
                memberText = memberText + ";";
            }
            TeamMember member = members.get(i);
            memberText = memberText + member.getName() + "|" + member.getContactDetails()
                    + "|" + member.getMemberRole();
        }

        String categoryText = "";
        for (int i = 0; i < animalCategories.size(); i++) {
            if (i > 0) {
                categoryText = categoryText + ";";
            }
            categoryText = categoryText + animalCategories.get(i).name();
        }

        String skillText = "";
        for (int i = 0; i < skills.size(); i++) {
            if (i > 0) {
                skillText = skillText + ";";
            }
            skillText = skillText + skills.get(i);
        }

        String equipmentText = "";
        for (int i = 0; i < equipment.size(); i++) {
            if (i > 0) {
                equipmentText = equipmentText + ";";
            }
            Equipment item = equipment.get(i);
            equipmentText = equipmentText + item.getEquipmentId() + "|" + item.getName();
        }

        String line = teamId + "," + memberText + "," + categoryText + "," + skillText + ","
                + equipmentText + "," + maxSimultaneousIncidents + "," + status.name();
        return line;
    }
}

