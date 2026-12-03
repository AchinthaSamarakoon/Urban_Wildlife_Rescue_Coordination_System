package wild_life_rescue;

import wild_life_rescue.io.FileManager;
import wild_life_rescue.service.IncidentManager;
import wild_life_rescue.ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        IncidentManager manager = new IncidentManager();
        FileManager fileManager = new FileManager("data/incidents.csv", "data/teams.csv");
        ConsoleUI ui = new ConsoleUI(manager, fileManager);
        ui.start();
    }

}
