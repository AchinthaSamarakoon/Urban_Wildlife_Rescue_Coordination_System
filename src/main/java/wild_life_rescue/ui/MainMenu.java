package wild_life_rescue.ui;


import java.util.ArrayList;
import wild_life_rescue.exception.FileOperationException;
import wild_life_rescue.io.FileManager;
import wild_life_rescue.service.IncidentManager;


public class MainMenu {

    private MainMenu() {}



    //starts the loop of the menu
    public static void run(IncidentManager manager, FileManager fileManager) {
        loadData(manager, fileManager);

        boolean running = true;
        while (running) {
            ConsolePrinter.printBanner("                        URBAN WILDLIFE RESCUE COORDINATION SYSTEM");
System.out.println("                           1. Incidents");
System.out.println("                           2. Teams");
System.out.println("                           3. Reports");
System.out.println("                           4. Concurrent operations");
System.out.println("                           0. Save and exit");

            int choice = InputReader.askChoice(0, 4);

            if (choice == 1) {
                IncidentMenu.run(manager, fileManager);
            } else if (choice == 2) {
                TeamMenu.run(manager, fileManager);
            } else if (choice == 3) {
                ReportMenu.run(manager);
            } else if (choice == 4) {                               // new branch
                ConcurrencyMenu.run(manager, fileManager);
            }
            else {
                saveData(manager, fileManager);
                ConsolePrinter.printMessage("                                           Goodbye.");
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
