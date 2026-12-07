package wild_life_rescue.io;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import wild_life_rescue.exception.FileOperationException;
import wild_life_rescue.exception.RescueSystemException;
import wild_life_rescue.model.*;
import wild_life_rescue.service.IncidentManager;

public class FileManagerTest {

    // JUnit gives every test its own temporary folder and deletes it afterwards,
    // so the real data files of the project are never touched
    @TempDir
    Path tempDir;

    private FileManager makeFileManager() {
        String incidentsPath = tempDir.resolve("incidents.csv").toString();
        String teamsPath = tempDir.resolve("teams.csv").toString();
        FileManager fileManager = new FileManager(incidentsPath, teamsPath);
        return fileManager;
    }

    private void writeText(String fileName, String text) throws IOException {
        File file = tempDir.resolve(fileName).toFile();
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(text);
        }
    }

    private RescueTeam makeTeam() throws RescueSystemException {
        ArrayList<TeamMember> members = new ArrayList<>();
        members.add(new TeamMember("Nimal Perera", "0771234567", "Leader"));
        ArrayList<AnimalType> types = new ArrayList<>();
        types.add(AnimalType.Bird);
        ArrayList<String> skills = new ArrayList<>();
        skills.add("climbing");
        ArrayList<Equipment> equipment = new ArrayList<>();
        equipment.add(new Equipment("E001", "climbing equipment"));
        RescueTeam team = new RescueTeam("T001", members, types, skills, equipment, 2);
        return team;
    }

    @Test
    void saveThenLoad_givesBackTheSameData() throws RescueSystemException {
        FileManager fileManager = makeFileManager();
        IncidentManager original = new IncidentManager();
        original.addTeam(makeTeam());
        Reporter reporter = new Reporter("Sunil Fernando", "0771112223", "Public");
        original.reportIncident(AnimalType.Bird, AnimalCondition.Injured, "Galle Road Colombo", 2, true,
                "climbing equipment", reporter);
        original.assignTeam("INC001", "T001");
        fileManager.saveAll(original);

        IncidentManager loaded = new IncidentManager();
        ArrayList<String> problems = fileManager.loadAll(loaded);

        assertEquals(0, problems.size());
        assertEquals(1, loaded.getTeams().size());
        assertEquals(1, loaded.getIncidents().size());
        RescueIncident incident = loaded.findIncident("INC001");
        assertEquals(AnimalType.Bird, incident.getAnimal().getAnimalType());
        assertEquals(90, incident.getPriorityScore());
        assertEquals(PriorityLevel.Critical, incident.getPriorityLevel());
        assertEquals(IncidentStatus.Assigned, incident.getStatus());
        // the assigned incident was given back to its team, so the workload is correct again
        assertEquals(1, loaded.findTeam("T001").getCurrentWorkload());
    }

    @Test
    void load_missingFilesAreNotAnError() {
        FileManager fileManager = makeFileManager();
        IncidentManager manager = new IncidentManager();
        ArrayList<String> problems = fileManager.loadAll(manager);
        assertEquals(0, problems.size());
        assertEquals(0, manager.getIncidents().size());
    }

    @Test
    void load_rowWithWrongColumnCountIsSkippedAndReported() throws IOException {
        String header = "incidentId,animalType,condition,location,count,immediateDanger,specialRequirements,"
                + "reporterName,reporterContact,reporterType,priorityScore,priorityLevel,status,assignedTeamId,reportedAt\n";
        writeText("incidents.csv", header + "INC001,Bird,Injured\n");
        FileManager fileManager = makeFileManager();
        IncidentManager manager = new IncidentManager();

        ArrayList<String> problems = fileManager.loadAll(manager);

        assertEquals(1, problems.size());
        assertEquals(0, manager.getIncidents().size());
    }

    @Test
    void load_unknownAnimalTypeSkipsThatRowButKeepsTheGoodOnes() throws IOException {
        String header = "incidentId,animalType,condition,location,count,immediateDanger,specialRequirements,"
                + "reporterName,reporterContact,reporterType,priorityScore,priorityLevel,status,assignedTeamId,reportedAt\n";
        String good = "INC001,Bird,Injured,Galle Road,2,true,,Sunil,0771112223,Public,90,Critical,Assignment_Pending,,2026-12-01T09:30:00\n";
        String bad = "INC002,Dragon,Injured,Nowhere,1,false,,Test,0700000000,Public,10,Low,Assignment_Pending,,2026-12-01T11:00:00\n";
        writeText("incidents.csv", header + good + bad);
        FileManager fileManager = makeFileManager();
        IncidentManager manager = new IncidentManager();

        ArrayList<String> problems = fileManager.loadAll(manager);

        assertEquals(1, problems.size());
        assertEquals(1, manager.getIncidents().size());
        assertEquals("INC001", manager.getIncidents().get(0).getIncidentId());
    }

    @Test
    void load_wrongNumberInsteadOfScoreIsSkipped() throws IOException {
        String header = "incidentId,animalType,condition,location,count,immediateDanger,specialRequirements,"
                + "reporterName,reporterContact,reporterType,priorityScore,priorityLevel,status,assignedTeamId,reportedAt\n";
        String bad = "INC001,Bird,Injured,Galle Road,2,true,,Sunil,0771112223,Public,abc,Critical,Assignment_Pending,,2026-12-01T09:30:00\n";
        writeText("incidents.csv", header + bad);
        FileManager fileManager = makeFileManager();
        IncidentManager manager = new IncidentManager();

        ArrayList<String> problems = fileManager.loadAll(manager);

        assertEquals(1, problems.size());
        assertEquals(0, manager.getIncidents().size());
    }

    @Test
    void load_duplicateIncidentIdIsSkipped() throws IOException {
        String header = "incidentId,animalType,condition,location,count,immediateDanger,specialRequirements,"
                + "reporterName,reporterContact,reporterType,priorityScore,priorityLevel,status,assignedTeamId,reportedAt\n";
        String row = "INC001,Bird,Injured,Galle Road,2,true,,Sunil,0771112223,Public,90,Critical,Assignment_Pending,,2026-12-01T09:30:00\n";
        writeText("incidents.csv", header + row + row);
        FileManager fileManager = makeFileManager();
        IncidentManager manager = new IncidentManager();

        ArrayList<String> problems = fileManager.loadAll(manager);

        assertEquals(1, problems.size());
        assertEquals(1, manager.getIncidents().size());
    }

    @Test
    void save_toAnImpossiblePathThrowsFileOperationException() {
        // a folder cannot be opened as a file, so writing must fail
        FileManager fileManager = new FileManager(tempDir.toString(), tempDir.toString());
        IncidentManager manager = new IncidentManager();
        try {
            fileManager.saveAll(manager);
            fail("Writing to a folder path should have thrown an exception");
        } catch (FileOperationException e) {
            assertNotNull(e.getMessage());
        }
    }
}