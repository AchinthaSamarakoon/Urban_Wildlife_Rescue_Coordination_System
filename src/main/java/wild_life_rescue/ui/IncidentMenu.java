package wild_life_rescue.ui;

import java.util.ArrayList;
import wild_life_rescue.exception.RescueSystemException;
import wild_life_rescue.io.FileManager;
import wild_life_rescue.model.*;
import wild_life_rescue.service.IncidentManager;

public class IncidentMenu {
    private IncidentMenu() {}

    //display the incident main menu and let the user inputs a number and it will guide the user to the valid menu depending on the user input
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
                ConsolePrinter.printBanner("PENDING INCIDENTS");
                ConsolePrinter.printIncidentList(manager.getPendingIncidents());
                ConsolePrinter.printBanner("ASSIGNED INCIDENTS");
                ConsolePrinter.printIncidentList(manager.getAssignedIncidents());
                ConsolePrinter.printBanner("COMPLETED INCIDENTS");
                ConsolePrinter.printIncidentList(manager.getCompletedIncidents());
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
        String requirements = InputReader.readLine("Special requirements (press Enter for none): ").replace(",", " ").replace(";", " ").replace("|", " ").trim();
        try {
            RescueIncident incident = manager.reportIncident(type, condition, location,
                    count, danger, requirements, reporter);
            ConsolePrinter.printMessage("Incident " + incident.getIncidentId() + " reported. Priority: "
                    + incident.getPriorityLevel() + " (score " + incident.getPriorityScore() + ")");
        } catch (RescueSystemException e) {
            ConsolePrinter.printMessage("Could not report the incident: " + e.getMessage());
        }
    }



    //lets the user edits a incident detail after entering a valid incident id
    private static void editIncident(IncidentManager manager) {
        ArrayList<RescueIncident> pending = manager.getPendingIncidents();
        ConsolePrinter.printIncidentList(pending);
        if (pending.size() == 0) {
            return;
        }
        String id = InputReader.askText("Incident ID to edit: ", "Incident ID");
        RescueIncident incident = manager.findIncident(id);
        if (incident == null) {
            ConsolePrinter.printMessage("No incident with ID " + id);
            return;
        }
        if (incident.getStatus() != IncidentStatus.Assignment_Pending) {
            ConsolePrinter.printMessage("Only pending incidents can be edited.");
            return;
        }

        System.out.println("  1. Animal type  2. Condition  3. Location");
        System.out.println("  4. Number of animals  5. Immediate danger  6. Special requirements");
        int field = InputReader.askChoice(1, 6);
        try {
            if (field == 1) {
                incident.setAnimal(new Animal(InputReader.askAnimalType()));
            } else if (field == 2) {
                incident.setCondition(InputReader.askCondition());
            } else if (field == 3) {
                incident.setLocation(InputReader.askLocation());
            } else if (field == 4) {
                incident.setNumberOfAnimals(InputReader.askNumber("Number of animals: ", "Number of animals"));
            } else if (field == 5) {
                incident.setImmediateDanger(InputReader.askYesNo("Is the animal in immediate danger?"));
            } else {
                incident.setSpecialRequirements(InputReader.readLine("Special requirements: ").trim());
            }
            manager.priorityCalculaterSender(incident);
            ConsolePrinter.printMessage("Incident updated. New priority: " + incident.getPriorityLevel()
                    + " (score " + incident.getPriorityScore() + ")");
        } catch (RescueSystemException e) {
            ConsolePrinter.printMessage("Could not update: " + e.getMessage());
        }
    }



    //shows the user pending incidents lists suggested incidents for the selected incident takes the team id and assign
    private static void assignTeam(IncidentManager manager) {
        ArrayList<RescueIncident> pending = manager.getPendingIncidents();
        ConsolePrinter.printIncidentList(pending);
        if (pending.size() == 0) {
            return;
        }
        String id = InputReader.askText("Incident ID to assign: ", "Incident ID");
        RescueIncident incident = manager.findIncident(id);
        if (incident == null) {
            ConsolePrinter.printMessage("No incident with ID " + id);
            return;
        }
        ArrayList<RescueTeam> suggested = manager.suggestTeams(incident);
        ConsolePrinter.printSuggestedTeams(suggested);
        String teamId = InputReader.askText("Team ID to assign: ", "Team ID");
        try {
            manager.assignTeam(incident.getIncidentId(), teamId);
            ConsolePrinter.printMessage("Team " + teamId + " assigned to " + incident.getIncidentId());
        } catch (RescueSystemException e) {
            ConsolePrinter.printMessage("Could not assign: " + e.getMessage());
        }
    }





    //shows the user currently assigned incidents and lets the user to make the incident complete after user input
    private static void completeIncident(IncidentManager manager) {
        ArrayList<RescueIncident> all = manager.getIncidents();
        ArrayList<RescueIncident> assigned = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getStatus() == IncidentStatus.Assigned) {
                assigned.add(all.get(i));
            }
        }
        ConsolePrinter.printIncidentList(assigned);
        if (assigned.size() == 0) {
            return;
        }
        String id = InputReader.askText("Incident ID to complete: ", "Incident ID");
        try {
            manager.completeIncident(id);
            ConsolePrinter.printMessage("Incident " + id + " marked as completed.");
        } catch (RescueSystemException e) {
            ConsolePrinter.printMessage("Could not complete: " + e.getMessage());
        }
    }
}
