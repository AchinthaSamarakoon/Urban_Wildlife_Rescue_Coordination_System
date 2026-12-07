package wild_life_rescue.concurrent;

import java.util.ArrayList;
import wild_life_rescue.model.RescueIncident;
import wild_life_rescue.model.RescueTeam;
import wild_life_rescue.service.IncidentManager;

// Example 3: searching for suitable teams for several pending incidents at the same time.
// One task searches for ONE incident and keeps its answer, so the main thread can read it later.
public class TeamSearchTask implements Runnable {
    private IncidentManager manager;
    private RescueIncident incident;
    private ArrayList<RescueTeam> suggestedTeams = new ArrayList<>();

    public TeamSearchTask(IncidentManager manager, RescueIncident incident) {
        this.manager = manager;
        this.incident = incident;
    }

    @Override
    public void run() {
        // the search only reads the team list (nothing is changed), so many threads can search together
        suggestedTeams = manager.suggestTeams(incident);
    }

    public RescueIncident getIncident() {
        return incident;
    }

    // only read this AFTER the thread has finished (after join), otherwise the search may not be done yet
    public ArrayList<RescueTeam> getSuggestedTeams() {
        return suggestedTeams;
    }
}