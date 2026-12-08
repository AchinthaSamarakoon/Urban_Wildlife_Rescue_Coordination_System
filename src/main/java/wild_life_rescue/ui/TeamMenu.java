package wild_life_rescue.ui;

import java.util.ArrayList;
import wild_life_rescue.exception.RescueSystemException;
import wild_life_rescue.io.FileManager;
import wild_life_rescue.model.*;
import wild_life_rescue.service.IncidentManager;

public class TeamMenu {

    private TeamMenu() {}

    //shows the main menu for the team menu and let the user input a number and guide them to the specific menu
    public static void run(IncidentManager manager, FileManager fileManager) {
        boolean running = true;
        while (running) {
            ConsolePrinter.printBanner("RESCUE TEAMS");
            System.out.println("  1. Add a team");
            System.out.println("  2. View all teams");
            System.out.println("  0. Back");
            System.out.println("  3. Delete a team");

            int choice = InputReader.askChoice(0, 3);

            if (choice == 1) {
                addTeam(manager);
                MainMenu.saveData(manager, fileManager);
            } else if (choice == 2) {
                ConsolePrinter.printTeams(manager.getTeams());
            }else if (choice == 3) {
                deleteTeam(manager);
                MainMenu.saveData(manager, fileManager);
            }else {
                running = false;
            }
        }
    }






    //lets the user create a new team consist of at least one member
    //this method gets the user input for each field one by one and validate it and get saved to the objects
    private static void addTeam(IncidentManager manager) {
        ConsolePrinter.printBanner("ADD A TEAM");
        String teamId = InputReader.askText("Team ID (e.g. T003): ", "Team ID");

        ArrayList<TeamMember> members = new ArrayList<>();
        boolean more = true;
        while (more) {
            String name = InputReader.askText("Member name: ", "Name");
            String contact = InputReader.askText("Member contact: ", "Contact");
            String role = InputReader.askText("Member role (Leader, Medic ...): ", "Role");
            members.add(new TeamMember(name, contact, role));
            more = InputReader.askYesNo("Add another member?");
        }

        ArrayList<AnimalType> categories = new ArrayList<>();
        more = true;
        while (more) {
            AnimalType type = InputReader.askAnimalType();
            if (categories.contains(type)) {
                ConsolePrinter.printMessage("Already added.");
            } else {
                categories.add(type);
            }
            more = InputReader.askYesNo("Add another animal category?");
        }

        ArrayList<String> skills = new ArrayList<>();
        more = InputReader.askYesNo("Add skills?");
        while (more) {
            skills.add(InputReader.askText("Skill: ", "Skill"));
            more = InputReader.askYesNo("Add another skill?");
        }

        ArrayList<Equipment> equipment = new ArrayList<>();
        more = InputReader.askYesNo("Add equipment?");
        while (more) {
            String equipmentId = InputReader.askText("Equipment ID (e.g. E010): ", "Equipment ID");
            String equipmentName = InputReader.askText("Equipment name: ", "Equipment name");
            try {
                equipment.add(new Equipment(equipmentId, equipmentName));
            } catch (RescueSystemException e) {
                ConsolePrinter.printMessage(e.getMessage());
            }
            more = InputReader.askYesNo("Add more equipment?");
        }

        int max = InputReader.askNumber("Maximum simultaneous incidents: ", "Maximum incidents");

        try {
            RescueTeam team = new RescueTeam(teamId, members, categories, skills, equipment, max);
            manager.addTeam(team);
            ConsolePrinter.printMessage("Team " + team.getTeamId() + " added.");
        } catch (RescueSystemException e) {
            ConsolePrinter.printMessage("Could not add the team: " + e.getMessage());
        }
    }





    //check whether the team exist and delete the team if the team currently not doing a job
    private static void deleteTeam(IncidentManager manager) {
        String id = InputReader.readLine("Team ID to delete: ").trim();
        try {
            manager.removeTeam(id);
            ConsolePrinter.printMessage("Team " + id + " deleted.");
        } catch (RescueSystemException e) {
            ConsolePrinter.printMessage("Could not delete: " + e.getMessage());
        }
    }
}

