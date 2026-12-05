package wild_life_rescue.ui;

import java.util.ArrayList;
import wild_life_rescue.exception.RescueSystemException;
import wild_life_rescue.io.FileManager;
import wild_life_rescue.model.*;
import wild_life_rescue.service.IncidentManager;

public class IncidentMenu {
    private IncidentMenu() {}

    public static void run(IncidentManager manager, FileManager fileManager) {
        boolean running = true;
        while (running) {
            ConsolePrinter.printBanner("INCIDENTS");
            System.out.println("  1. Report a new incident");
            System.out.println("  2. View all incidents (most urgent first)");
            System.out.println("  3. View pending incidents");
            System.out.println("  4. Edit a pending incident");
            System.out.println("  5. Assign a team");
            System.out.println("  6. Mark an incident as completed");
            System.out.println("  0. Back");

            int choice = InputReader.askChoice(0, 6);

            if (choice == 1) {
                reportIncident(manager);
                MainMenu.saveData(manager, fileManager);
            } else if (choice == 2) {
                ConsolePrinter.printIncidentList(manager.getSortedIncidents());
            } else if (choice == 3) {
                ConsolePrinter.printIncidentList(manager.getPendingIncidents());
            } else if (choice == 4) {
                editIncident(manager);
                MainMenu.saveData(manager, fileManager);
            } else if (choice == 5) {
                assignTeam(manager);
                MainMenu.saveData(manager, fileManager);
            } else if (choice == 6) {
                completeIncident(manager);
                MainMenu.saveData(manager, fileManager);
            } else {
                running = false;
            }
        }
    }


    //takes the inputs for the report from the user and passes it onto the input reader to validate the user input
    private static void reportIncident(IncidentManager manager) {
        ConsolePrinter.printBanner("REPORT AN INCIDENT");
        String name = InputReader.askText("Your name: ", "Name");
        String contact = InputReader.askText("Your contact number: ", "Contact");
        System.out.println("  Reporter type: 1. Public   2. Staff");
        int typeChoice = InputReader.askChoice(1, 2);
        String reporterType;
        if (typeChoice == 1) {
            reporterType = "Public";
        } else {
            reporterType = "Staff";
        }
        Reporter reporter = new Reporter(name, contact, reporterType);

        AnimalType type = InputReader.askAnimalType();
        AnimalCondition condition = InputReader.askCondition();
        String location = InputReader.askLocation();
        int count = InputReader.askNumber("Number of animals: ", "Number of animals");
        boolean danger = InputReader.askYesNo("Is the animal in immediate danger?");
        String requirements = InputReader.readLine("Special requirements (press Enter for none): ").trim();

        try {
            RescueIncident incident = manager.reportIncident(type, condition, location,
                    count, danger, requirements, reporter);
            ConsolePrinter.printMessage("Incident " + incident.getIncidentId() + " reported. Priority: "
                    + incident.getPriorityLevel() + " (score " + incident.getPriorityScore() + ")");
        } catch (RescueSystemException e) {
            ConsolePrinter.printMessage("Could not report the incident: " + e.getMessage());
        }
    }


}
