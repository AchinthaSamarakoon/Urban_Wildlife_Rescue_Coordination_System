package wild_life_rescue.service;

import java.util.ArrayList;
import wild_life_rescue.exception.*;
import wild_life_rescue.model.*;

public class IncidentManager {

    private ArrayList<RescueIncident> incidents;
    private ArrayList<RescueTeam> teams;
    private PriorityCalculator calculator;
    private TeamMatcher matcher;
    private int nextIncidentNumber;

    public IncidentManager(){

        incidents = new ArrayList<>();
        teams = new ArrayList<>();
        calculator = new PriorityCalculator();
        matcher = new TeamMatcher();
        nextIncidentNumber = 1;
    }

    //getters
    public ArrayList<RescueIncident> getIncidents() { return incidents; }
    public ArrayList<RescueTeam> getTeams() { return teams; }


    //search for incident with the incident id
    public RescueIncident findIncident(String incidentId){
        if(incidentId == null||incidentId.isBlank()){
            return null;
        }
        for(int i = 0; i < incidents.size(); i++){
            if(incidents.get(i).getIncidentId().equalsIgnoreCase(incidentId.trim())){
                return incidents.get(i);
            }
        }
        return null;
    }



    //search for team with teamId
    public RescueTeam findTeam(String teamId){
        if(teamId == null||teamId.isBlank()){
            return null;
        }
        for(int i = 0; i < teams.size(); i++){
            if(teams.get(i).getTeamId().equalsIgnoreCase(teamId.trim())){
                return teams.get(i);
            }
        }
        return null;
    }


    //add a incident after searching whether that incident id already exists
    public void addIncident(RescueIncident incident) throws DuplicateIncidentException{
        if(findIncident(incident.getIncidentId()) != null){
            throw new DuplicateIncidentException("Incident ID : " + incident.getIncidentId() + " already exists");
        }
        incidents.add(incident);
    }

    //add a team after searching whether that team id already exists
    public void addTeam(RescueTeam team)throws InvalidTeamInfoException{
        if(findTeam(team.getTeamId()) != null){
            throw new InvalidTeamInfoException("Team ID : " + team.getTeamId() + " already exists");
        }
        teams.add(team);
    }

    //Generates incident id with the correct format: INC001
    private String incidentIdGenerator(){
        String id = "";
        boolean idIsFree = false;
        while(!idIsFree){
            String number=String.valueOf(nextIncidentNumber);
            while(number.length()<3){
                number="0" + number;
            }
            id="INC" + number;
            nextIncidentNumber=nextIncidentNumber+1;
            RescueIncident existing = findIncident(id);
            if(existing == null){
                idIsFree = true;
            }
        }
        return id;
    }

    //creates the incident with a new id and calculates its priority
    public RescueIncident reportIncident(AnimalType type, AnimalCondition condition, String location,
                                         int numberOfAnimals, boolean immediateDanger,
                                         String specialRequirements, Reporter reporter) throws RescueSystemException{
        Animal animal=new Animal(type);
        String newId = incidentIdGenerator();
        RescueIncident incident= new RescueIncident(newId, animal, condition,
                location, numberOfAnimals, immediateDanger, specialRequirements, reporter);
        priorityCalculaterSender(incident);
        addIncident(incident);
        return incident;
    }

    //gets the incident and send it the methods in the priority calculator class
    public void priorityCalculaterSender(RescueIncident incident) throws InvalidPriorityException {
        int score = calculator.calculateScore(incident.getCondition(), incident.isImmediateDanger(),
                incident.getNumberOfAnimals(), incident.getLocation());
        PriorityLevel level = calculator.finalPriorityLevel(score);
        incident.setPriority(score, level);
    }

    // returns all incidents with the most urgent first (Critical before High and so on)
    public ArrayList<RescueIncident> getSortedIncidents() {
        ArrayList<RescueIncident> sorted = new ArrayList<>(incidents);   // make a copy and sort that copy not the original
        sortByUrgency(sorted);
        return sorted;
    }


    // Loops through incidents, collects only those with IncidentStatus.Assignment_Pending
    // sorts that filtered list by urgency, and returns it.
    public ArrayList<RescueIncident> getPendingIncidents() {
        ArrayList<RescueIncident> pending = new ArrayList<>();
        for (int i = 0; i < incidents.size(); i++) {
            RescueIncident current = incidents.get(i);
            IncidentStatus status = current.getStatus();
            if (status == IncidentStatus.Assignment_Pending) {
                pending.add(current);
            }
        }
        sortByUrgency(pending);
        return pending;
    }



    // Loops through incidents, collects only those with IncidentStatus.Completed
    // sorts that filtered list by urgency, and returns it.
    public ArrayList<RescueIncident> getCompletedIncidents() {
        ArrayList<RescueIncident> completed = new ArrayList<>();
        for (int i = 0; i < incidents.size(); i++) {
            RescueIncident current = incidents.get(i);
            IncidentStatus status = current.getStatus();
            if (status == IncidentStatus.Completed) {
                completed.add(current);
            }
        }
        sortByUrgency(completed);
        return completed;
    }




    // Loops through incidents, collects only those with IncidentStatus.Assigned
// sorts that filtered list by urgency, and returns it.
    public ArrayList<RescueIncident> getAssignedIncidents() {
        ArrayList<RescueIncident> assigned = new ArrayList<>();
        for (int i = 0; i < incidents.size(); i++) {
            RescueIncident current = incidents.get(i);
            IncidentStatus status = current.getStatus();
            if (status == IncidentStatus.Assigned) {
                assigned.add(current);
            }
        }
        sortByUrgency(assigned);
        return assigned;
    }


    // selection sort: each round, move the most urgent incident to the front
    private void sortByUrgency(ArrayList<RescueIncident> list) {
        for (int i = 0; i < list.size() - 1; i++) {
            int mostUrgent = i;
            for (int j = i + 1; j < list.size(); j++) {
                if (list.get(j).compareTo(list.get(mostUrgent)) < 0) {
                    mostUrgent = j;
                }
            }
            RescueIncident temp = list.get(i);
            list.set(i, list.get(mostUrgent));
            list.set(mostUrgent, temp);
        }
    }



                                                //Team matching//


    //gets the incident's animal type and special requirements and seed it to findSuitableTeams() method
    public ArrayList<RescueTeam> suggestTeams(RescueIncident incident) {
        AnimalType type = incident.getAnimal().getAnimalType();
        // the special requirements text is used as the required equipment (e.g. "climbing equipment")
        String requiredEquipment = incident.getSpecialRequirements();
        ArrayList<RescueTeam> suitableTeams = matcher.findSuitableTeams(teams, type, "", requiredEquipment);
        return suitableTeams;
    }


    //checks the incident and team details are valid before assigning
    public void assignTeam(String incidentId, String teamId) throws RescueSystemException {
        RescueIncident incident = findIncident(incidentId);
        if (incident == null) {
            throw new RescueSystemException("No incident with ID " + incidentId);
        }
        RescueTeam team = findTeam(teamId);
        if (team == null) {
            throw new InvalidTeamInfoException("No team with ID " + teamId);
        }
        IncidentStatus status = incident.getStatus();
        if (status != IncidentStatus.Assignment_Pending) {
            throw new RescueSystemException("Incident " + incident.getIncidentId() + " is not waiting for a team.");
        }
        AnimalType type = incident.getAnimal().getAnimalType();
        boolean canHandleAnimal = team.canHandle(type);
        if (!canHandleAnimal) {
            throw new InvalidTeamInfoException("Team " + team.getTeamId() + " cannot handle this animal type.");
        }
        matcher.assignTeam(team, incident.getIncidentId(), incident.getSpecialRequirements());
        // the lines below only run if no exception was thrown above
        incident.setAssignedTeamId(team.getTeamId());
        incident.setStatus(IncidentStatus.Assigned);
    }


    //checks the incident and team details are valid after the completion of a incident
    public void completeIncident(String incidentId) throws RescueSystemException {
        RescueIncident incident = findIncident(incidentId);
        if (incident == null) {
            throw new RescueSystemException("No incident with ID " + incidentId);
        }
        IncidentStatus status = incident.getStatus();
        if (status != IncidentStatus.Assigned) {
            throw new RescueSystemException("Only an assigned incident can be completed.");
        }
        RescueTeam team = findTeam(incident.getAssignedTeamId());
        if (team != null) {
            team.completeIncident(incident.getIncidentId());
        }
        incident.setStatus(IncidentStatus.Completed);
    }







    //removes a team only if it has no active incidents
    public void removeTeam(String teamId) throws RescueSystemException {
        RescueTeam team = findTeam(teamId);
        if (team == null) {
            throw new InvalidTeamInfoException("No team with ID " + teamId);
        }
        int workload = team.getCurrentWorkload();
        if (workload > 0) {
            throw new TeamUnavailableException("Team " + teamId + " still has active incidents.");
        }
        teams.remove(team);
    }

}
