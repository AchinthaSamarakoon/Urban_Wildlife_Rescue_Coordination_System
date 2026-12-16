package wild_life_rescue.ui;


import java.util.ArrayList;
import wild_life_rescue.exception.FileOperationException;
import wild_life_rescue.io.FileManager;
import wild_life_rescue.service.IncidentManager;


public class MainMenu {

    private MainMenu() {}



    //starts the loop of the menu
    //login screen, each user type gets its own menu and can come back here with 0
    public static void run(IncidentManager manager, FileManager fileManager) {
        loadData(manager, fileManager);

        boolean running = true;
        while (running) {
            ConsolePrinter.printBanner("                        URBAN WILDLIFE RESCUE COORDINATION SYSTEM");
            System.out.println("                           Log in as:");
            System.out.println("                           1. Rescue Coordinator");
            System.out.println("                           2. Rescue Team");
            System.out.println("                           3. Reporter");
            System.out.println("                           0. Save and exit");

            int choice = InputReader.askChoice(0, 3);

            if (choice == 1) {
                runCoordinatorMenu(manager, fileManager);
            } else if (choice == 2) {
                runTeamMenu(manager, fileManager);
            } else if (choice == 3) {
                runReporterMenu(manager, fileManager);
            } else {
                saveData(manager, fileManager);
                ConsolePrinter.printMessage("                                           Goodbye.");
                running = false;
            }
        }
    }


    //menu for the rescue coordinator, has everything
    private static void runCoordinatorMenu(IncidentManager manager, FileManager fileManager) {
        boolean running = true;
        while (running) {
            ConsolePrinter.printBanner("                        RESCUE COORDINATOR");
            System.out.println("                           1. Incidents");
            System.out.println("                           2. Manage Teams");
            System.out.println("                           3. Reports");
            System.out.println("                           4. Concurrent operations");
            System.out.println("                           0. Back to login");

            int choice = InputReader.askChoice(0, 4);

            if (choice == 1) {
                IncidentMenu.run(manager, fileManager);
            } else if (choice == 2) {
                TeamMenu.run(manager, fileManager);
            } else if (choice == 3) {
                ReportMenu.run(manager, fileManager);
            } else if (choice == 4) {
                ConcurrencyMenu.run(manager, fileManager);
            } else {
                running = false;
            }
        }
    }


    //menu for the rescue team, they can only view and mark an incident as completed
    private static void runTeamMenu(IncidentManager manager, FileManager fileManager) {
        boolean running = true;
        while (running) {
            ConsolePrinter.printBanner("                        RESCUE TEAM");
            System.out.println("                           1. View all incidents (by status)");
            System.out.println("                           2. View pending incidents");
            System.out.println("                           3. View all teams");
            System.out.println("                           4. View report");
            System.out.println("                           5. Mark an incident as completed");
            System.out.println("                           0. Back to login");

            int choice = InputReader.askChoice(0, 5);

            if (choice == 1) {
                ConsolePrinter.printBanner("PENDING INCIDENTS");
                ConsolePrinter.printIncidentList(manager.getPendingIncidents());
                ConsolePrinter.printBanner("ASSIGNED INCIDENTS");
                ConsolePrinter.printIncidentList(manager.getAssignedIncidents());
                ConsolePrinter.printBanner("COMPLETED INCIDENTS");
                ConsolePrinter.printIncidentList(manager.getCompletedIncidents());
            } else if (choice == 2) {
                ConsolePrinter.printIncidentList(manager.getPendingIncidents());
            } else if (choice == 3) {
                ConsolePrinter.printTeams(manager.getTeams());
            } else if (choice == 4) {
                ReportMenu.run(manager, fileManager);
            } else if (choice == 5) {
                IncidentMenu.completeIncident(manager);
                saveData(manager, fileManager);
            } else {
                running = false;
            }
        }
    }


    //menu for the reporter, they can only report an incident
    private static void runReporterMenu(IncidentManager manager, FileManager fileManager) {
        boolean running = true;
        while (running) {
            ConsolePrinter.printBanner("                        REPORTER");
            System.out.println("                           1. Report a new incident");
            System.out.println("                           0. Back to login");

            int choice = InputReader.askChoice(0, 1);

            if (choice == 1) {
                IncidentMenu.reportIncident(manager);
                saveData(manager, fileManager);
            } else {
                running = false;
            }
        }
    }

    //loads the saved data into the incidentManager at startup and shows if there are any errors
    private static void loadData(IncidentManager manager, FileManager fileManager) {
        ArrayList<String> problems = fileManager.loadAll(manager);
        for (int i = 0; i < problems.size(); i++) {
            ConsolePrinter.printMessage(problems.get(i));
        }
    }


    //saves the current data in the system to the files
    public static boolean saveData(IncidentManager manager, FileManager fileManager) {
        boolean saved = false;
        try {
            fileManager.saveAll(manager);
            saved = true;
        } catch (FileOperationException e) {
            ConsolePrinter.printMessage(e.getMessage());
        }
        if (saved) {
            return true;
        } else {
            return false;
        }
    }


}
