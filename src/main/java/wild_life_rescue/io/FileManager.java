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


}
