package wild_life_rescue.concurrent;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import wild_life_rescue.model.AnimalCondition;
import wild_life_rescue.model.AnimalType;
import wild_life_rescue.model.PriorityLevel;
import wild_life_rescue.model.Reporter;
import wild_life_rescue.model.RescueIncident;
import wild_life_rescue.model.RescueTeam;
import wild_life_rescue.service.IncidentManager;

public class IncidentIntakeWorkerTest {

    private String[] makeReport(String animal, String location) {
        String[] report = {"Sunil Fernando", "0771112223", animal, "Injured", location, "2", "yes", ""};
        return report;
    }

    private void startAndWait(ArrayList<Thread> threads) throws InterruptedException {
        for (int i = 0; i < threads.size(); i++) {
            threads.get(i).start();
        }
        for (int i = 0; i < threads.size(); i++) {
            threads.get(i).join();
        }
    }

    @Test
    void manyWorkersAtOnce_everyReportGetsItsOwnUniqueId() throws InterruptedException {
        IncidentManager manager = new IncidentManager();
        ArrayList<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            IncidentIntakeWorker worker = new IncidentIntakeWorker(manager, makeReport("Bird", "Galle Road"));
            threads.add(new Thread(worker, "Intake-" + (i + 1)));
        }
        startAndWait(threads);

        ArrayList<RescueIncident> incidents = manager.getIncidents();
        assertEquals(50, incidents.size());
        // no two incidents may share an id
        for (int i = 0; i < incidents.size(); i++) {
            for (int j = i + 1; j < incidents.size(); j++) {
                assertNotEquals(incidents.get(i).getIncidentId(), incidents.get(j).getIncidentId());
            }
        }
    }

    @Test
    void invalidReportsAreRejectedWithoutStoppingTheValidOnes() throws InterruptedException {
        IncidentManager manager = new IncidentManager();
        ArrayList<Thread> threads = new ArrayList<>();
        threads.add(new Thread(new IncidentIntakeWorker(manager, makeReport("Bird", "Galle Road"))));
        threads.add(new Thread(new IncidentIntakeWorker(manager, makeReport("Dragon", "Galle Road"))));
        threads.add(new Thread(new IncidentIntakeWorker(manager, makeReport("Mammal", ""))));
        threads.add(new Thread(new IncidentIntakeWorker(manager, makeReport("Reptile", "Pettah market"))));
        startAndWait(threads);

        assertEquals(2, manager.getIncidents().size());
    }

    @Test
    void priorityTask_recalculatesEveryIncident() throws Exception {
        IncidentManager manager = new IncidentManager();
        ArrayList<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            IncidentIntakeWorker worker = new IncidentIntakeWorker(manager, makeReport("Bird", "Galle Road"));
            threads.add(new Thread(worker));
        }
        startAndWait(threads);

        ArrayList<RescueIncident> incidents = manager.getIncidents();
        ArrayList<Thread> priorityThreads = new ArrayList<>();
        for (int i = 0; i < incidents.size(); i++) {
            incidents.get(i).setPriority(1, PriorityLevel.Low);
            priorityThreads.add(new Thread(new PriorityTask(manager, incidents.get(i))));
        }
        startAndWait(priorityThreads);

        for (int i = 0; i < incidents.size(); i++) {
            assertEquals(90, incidents.get(i).getPriorityScore());
        }
    }

    @Test
    void teamSearchTask_keepsItsResultAfterTheThreadFinishes() throws Exception {
        IncidentManager manager = new IncidentManager();
        manager.reportIncident(AnimalType.Bird, AnimalCondition.Injured,
                "Galle Road", 1, false, "", new Reporter("Sunil", "0771112223", "Public"));
        RescueIncident incident = manager.getIncidents().get(0);

        TeamSearchTask task = new TeamSearchTask(manager, incident);
        Thread thread = new Thread(task);
        thread.start();
        thread.join();

        ArrayList<RescueTeam> found = task.getSuggestedTeams();
        assertEquals(0, found.size());   // no teams were added, so nothing can be suggested
        assertEquals("INC001", task.getIncident().getIncidentId());
    }
}