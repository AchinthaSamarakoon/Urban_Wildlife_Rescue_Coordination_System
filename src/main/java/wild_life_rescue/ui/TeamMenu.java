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

            int choice = InputReader.askChoice(0, 2);

            if (choice == 1) {
                addTeam(manager);
                MainMenu.saveData(manager, fileManager);
            } else if (choice == 2) {
                ConsolePrinter.printTeams(manager.getTeams());
            } else {
                running = false;
            }
        }
    }

}
