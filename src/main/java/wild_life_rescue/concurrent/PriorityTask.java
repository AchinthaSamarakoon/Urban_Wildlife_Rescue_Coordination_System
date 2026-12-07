package wild_life_rescue.concurrent;

import wild_life_rescue.exception.InvalidPriorityException;
import wild_life_rescue.model.RescueIncident;
import wild_life_rescue.service.IncidentManager;

// Example 2: calculating priorities at the same time.
// One task calculates the priority of ONE incident.
public class PriorityTask implements Runnable {
    private IncidentManager manager;
    private RescueIncident incident;

    public PriorityTask(IncidentManager manager, RescueIncident incident) {
        this.manager = manager;
        this.incident = incident;
    }

    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        try {
            // each task only changes its own incident, so no two threads touch the same data
            // and no synchronized block is needed here
            manager.priorityCalculaterSender(incident);
            System.out.println("  [" + threadName + "] " + incident.getIncidentId()
                    + " -> " + incident.getPriorityLevel() + " (score " + incident.getPriorityScore() + ")");
        } catch (InvalidPriorityException e) {
            System.out.println("  [" + threadName + "] " + incident.getIncidentId() + " failed: " + e.getMessage());
        }
    }
}