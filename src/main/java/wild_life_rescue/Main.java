package wild_life_rescue;

import wild_life_rescue.io.FileManager;
import wild_life_rescue.service.IncidentManager;
import wild_life_rescue.ui.MainMenu;

public class Main {
    public static void main(String[] args) {
        IncidentManager manager = new IncidentManager();
        FileManager fileManager = new FileManager("data/incidents.csv", "data/teams.csv");
        MainMenu.run(manager, fileManager);
    }
}