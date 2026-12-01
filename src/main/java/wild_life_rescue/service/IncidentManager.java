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
        RescueIncident incident= new RescueIncident(incidentIdGenerator(), animal, condition,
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


}
