package wild_life_rescue.io;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import wild_life_rescue.exception.*;
import wild_life_rescue.model.*;
import wild_life_rescue.service.IncidentManager;
import wild_life_rescue.service.Validator;


// Assumed file format: the first line is a header, every other line is one record.
// Values are separated by commas. In a team row the members (name|contact|role),
// animal categories, skills and equipment (id|name) are lists separated by ;

public class FileManager {
    //Header for the incident csv and the team csv
    private static final String INCIDENT_HEADER = "incidentId,animalType,condition,location,count,"
            + "immediateDanger,specialRequirements,reporterName,reporterContact,reporterType,"
            + "priorityScore,priorityLevel,status,assignedTeamId,reportedAt";
    private static final String TEAM_HEADER = "teamId,members,animalCategories,skills,equipment,"
            + "maxIncidents,status";

    //variables consist of the incident and team csv paths
    private String incidentsPath;
    private String teamsPath;

    public FileManager(String incidentsPath, String teamsPath) {
        this.incidentsPath = incidentsPath;
        this.teamsPath = teamsPath;
    }

    //Saving to csv form the system

    //calls the saveAll method first and saveIncidents after
    public void saveAll(IncidentManager manager) throws FileOperationException {
        saveTeams(manager.getTeams());
        saveIncidents(manager.getIncidents());
    }

    //creates a array list called lines and loop through the incident and make the lines and hand it over to the write files method
    //it also adds the header 1st
    public void saveIncidents(ArrayList<RescueIncident> incidents) throws FileOperationException {
        ArrayList<String> lines = new ArrayList<>();
        lines.add(INCIDENT_HEADER);
        for (int i = 0; i < incidents.size(); i++) {
            lines.add(incidents.get(i).toCsvFormat());
        }
        writeFile(incidentsPath, lines);
    }

    //creates a array list called lines and loop through the teams and make the lines and hand it over to the write files method
    //it also adds the header 1st
    public void saveTeams(ArrayList<RescueTeam> teams) throws FileOperationException {
        ArrayList<String> lines = new ArrayList<>();
        lines.add(TEAM_HEADER);
        for (int i = 0; i < teams.size(); i++) {
            lines.add(teams.get(i).toCsvFormat());
        }
        writeFile(teamsPath, lines);
    }


    //opens a buffered reader and write to the csv with a loop
    //also check whether the file exist or not first and after
    private void writeFile(String path, ArrayList<String> lines) throws FileOperationException {
        File file = new File(path);
        File folder = file.getParentFile();
        if (folder != null && !folder.exists()) {
            folder.mkdirs();
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (int i = 0; i < lines.size(); i++) {
                writer.write(lines.get(i));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new FileOperationException("Could not write to " + path, e);
        }
    }

    //writes the rescue report lines into a text file
    public void saveReport(String path, ArrayList<String> lines) throws FileOperationException {
        writeFile(path, lines);
    }



    //loading data into the system

    //calls all the loading methods
    //and creates a list to add errors happened during the data loading
    public ArrayList<String> loadAll(IncidentManager manager) {
        ArrayList<String> problems = new ArrayList<>();
        try {
            problems.addAll(loadTeams(manager));
            problems.addAll(loadIncidents(manager));
        } catch (FileOperationException e) {
            problems.add(e.getMessage());
        }
        restoreAssignments(manager, problems);
        return problems;
    }


    //Read lines from the teams csv using a loop that counts per line and also skips blank lines and faulty lines
    public ArrayList<String> loadTeams(IncidentManager manager) throws FileOperationException {
        ArrayList<String> problems = new ArrayList<>();
        ArrayList<String> lines = readFile(teamsPath);
        for (int i = 1; i < lines.size(); i++) {          // i = 1 skips the header line
            if (lines.get(i).isBlank()) {
                continue;
            }
            try {
                RescueTeam team = parseTeam(lines.get(i));
                manager.addTeam(team);
            } catch (RescueSystemException e) {
                problems.add("Teams file, line " + (i + 1) + " skipped: " + e.getMessage());
            } catch (RuntimeException e) {
                problems.add("Teams file, line " + (i + 1) + " skipped: the data is not in the expected format.");
            }
        }
        return problems;
    }


    //Read lines from the teams csv using a loop that counts per line and also skips blank lines and faulty lines
    public ArrayList<String> loadIncidents(IncidentManager manager) throws FileOperationException {
        ArrayList<String> problems = new ArrayList<>();
        ArrayList<String> lines = readFile(incidentsPath);
        for (int i = 1; i < lines.size(); i++) {          // i = 1 skips the header line
            if (lines.get(i).isBlank()) {
                continue;
            }
            try {
                RescueIncident incident = parseIncident(lines.get(i));
                manager.addIncident(incident);
            } catch (RescueSystemException e) {
                problems.add("Incidents file, line " + (i + 1) + " skipped: " + e.getMessage());
            } catch (RuntimeException e) {
                problems.add("Incidents file, line " + (i + 1) + " skipped: the data is not in the expected format.");
            }
        }
        return problems;
    }

    //checks whether the file does not exist yet
    //and creates a list to add errors happened during the data writing
    private ArrayList<String> readFile(String path) throws FileOperationException {
        ArrayList<String> lines = new ArrayList<>();
        File file = new File(path);
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line = reader.readLine();
                while (line != null) {
                    lines.add(line);
                    line = reader.readLine();
                }
            } catch (IOException e) {
                throw new FileOperationException("Could not read " + path, e);
            }
        }
        return lines;
    }






    // Turning a row into an object



    //splits the csv into 15 fields checking the column count and converts each into its matching java object
    //and returns the incident
    private RescueIncident parseIncident(String line) throws RescueSystemException {
        String[] parts = line.split(",", -1);
        if (parts.length != 15) {
            throw new InvalidCsvDataException("expected 15 columns but found " + parts.length);
        }
        AnimalType type = Validator.animalTypeValidator(parts[1]);
        AnimalCondition condition = AnimalCondition.valueOf(parts[2]);
        int count = Integer.parseInt(parts[4]);
        boolean danger = Boolean.parseBoolean(parts[5]);
        Reporter reporter = new Reporter(parts[7], parts[8], parts[9]);

        RescueIncident incident = new RescueIncident(parts[0], new Animal(type), condition,
                parts[3], count, danger, parts[6], reporter);

        incident.setPriority(Integer.parseInt(parts[10]), PriorityLevel.valueOf(parts[11]));
        incident.setStatus(IncidentStatus.valueOf(parts[12]));
        incident.setAssignedTeamId(parts[13]);
        incident.setReportedAt(LocalDateTime.parse(parts[14]));
        return incident;
    }


    //splits the csv into 7 fields checking the column count and converts each into its matching java object
    //and returns the incident
    private RescueTeam parseTeam(String line) throws RescueSystemException {
        String[] parts = line.split(",", -1);
        if (parts.length != 7) {
            throw new InvalidCsvDataException("expected 7 columns but found " + parts.length);
        }

        ArrayList<TeamMember> members = new ArrayList<>();
        String[] memberItems = parts[1].split(";");
        for (int i = 0; i < memberItems.length; i++) {
            String[] details = memberItems[i].split("\\|");
            members.add(new TeamMember(details[0], details[1], details[2]));
        }

        ArrayList<AnimalType> categories = new ArrayList<>();
        String[] categoryItems = parts[2].split(";");
        for (int i = 0; i < categoryItems.length; i++) {
            categories.add(Validator.animalTypeValidator(categoryItems[i]));
        }

        ArrayList<String> skills = new ArrayList<>();
        if (!parts[3].isBlank()) {
            String[] skillItems = parts[3].split(";");
            for (int i = 0; i < skillItems.length; i++) {
                skills.add(skillItems[i]);
            }
        }

        ArrayList<Equipment> equipment = new ArrayList<>();
        if (!parts[4].isBlank()) {
            String[] equipmentItems = parts[4].split(";");
            for (int i = 0; i < equipmentItems.length; i++) {
                String[] details = equipmentItems[i].split("\\|");
                equipment.add(new Equipment(details[0], details[1]));
            }
        }

        int max = Integer.parseInt(parts[5]);
        RescueTeam team = new RescueTeam(parts[0], members, categories, skills, equipment, max);
        team.setStatus(TeamStatus.valueOf(parts[6]));
        return team;
    }


    //after the both csv files have been read
    // load those rescue incident objects back to their rescue teams object linking those two
    //by looping through every loaded incident
    //its basically for reconnecting the assigned incidents back to their assigned teams
    //it connects back the two classes together
    private void restoreAssignments(IncidentManager manager, ArrayList<String> problems) {
        ArrayList<RescueIncident> incidents = manager.getIncidents();
        for (int i = 0; i < incidents.size(); i++) {
            RescueIncident incident = incidents.get(i);
            if (incident.getStatus() == IncidentStatus.Assigned) {
                RescueTeam team = manager.findTeam(incident.getAssignedTeamId());
                if (team == null) {
                    problems.add("Incident " + incident.getIncidentId()
                            + " was assigned to an unknown team, so it is pending again.");
                    incident.setStatus(IncidentStatus.Assignment_Pending);
                    incident.setAssignedTeamId("");
                } else {
                    try {
                        team.assignIncident(incident.getIncidentId());
                    } catch (TeamUnavailableException e) {
                        problems.add("Could not restore " + incident.getIncidentId() + ": " + e.getMessage());
                    }
                }
            }
        }
    }

}
