package wild_life_rescue.ui;

import java.util.ArrayList;
import wild_life_rescue.concurrent.IncidentIntakeWorker;
import wild_life_rescue.concurrent.PriorityTask;
import wild_life_rescue.concurrent.TeamSearchTask;
import wild_life_rescue.io.FileManager;
import wild_life_rescue.model.RescueIncident;
import wild_life_rescue.model.RescueTeam;
import wild_life_rescue.service.IncidentManager;

public class ConcurrencyMenu {

    private ConcurrencyMenu() {
    }

    public static void run(IncidentManager manager, FileManager fileManager) {
        boolean running = true;
        while (running) {
            ConsolePrinter.printBanner("CONCURRENT OPERATIONS");
            System.out.println("  1. Process a batch of reports at the same time");
            System.out.println("  2. Recalculate all pending priorities at the same time");
            System.out.println("  3. Search teams for all pending incidents at the same time");
            System.out.println("  0. Back");

            int choice = InputReader.askChoice(0, 3);

            if (choice == 1) {
                processReports(manager);
                MainMenu.saveData(manager, fileManager);
            } else if (choice == 2) {
                recalculatePriorities(manager);
                MainMenu.saveData(manager, fileManager);
            } else if (choice == 3) {
                searchTeams(manager);
            } else {
                running = false;
            }
        }
    }

    // Example 1: every report in the batch gets its own thread
    private static void processReports(IncidentManager manager) {
        // name, contact, animal, condition, location, count, danger, requirements
        String[][] batch = {
                {"Sunil Fernando", "0771112223", "Bird", "Injured", "Galle Road Colombo", "2", "yes", "climbing equipment"},
                {"Amaya Silva", "0712223334", "Mammal", "Trapped", "Old tree in Kandy", "1", "no", ""},
                {"Nuwan Perera", "0723334445", "Reptile", "Abandoned", "Pettah market", "3", "no", ""},
                {"Hasini De Silva", "0734445556", "Dragon", "Injured", "Colombo Fort", "1", "yes", ""},
                {"Kasun Bandara", "0745556667", "Mammal", "Injured", "", "1", "no", ""}
        };

        ConsolePrinter.printMessage("Starting " + batch.length + " threads...");
        ArrayList<Thread> threads = new ArrayList<>();
        for (int i = 0; i < batch.length; i++) {
            IncidentIntakeWorker worker = new IncidentIntakeWorker(manager, batch[i]);
            Thread thread = new Thread(worker, "Intake-" + (i + 1));
            threads.add(thread);
            thread.start();                 // start() makes the thread run worker.run() on its own
        }
        waitForAll(threads);
        ConsolePrinter.printMessage("All reports processed. Incidents now:");
        ConsolePrinter.printIncidentList(manager.getSortedIncidents());
    }

    // Example 2: every pending incident gets its own priority task
    private static void recalculatePriorities(IncidentManager manager) {
        ArrayList<RescueIncident> pending = manager.getPendingIncidents();
        ConsolePrinter.printMessage("Starting " + pending.size() + " threads...");
        ArrayList<Thread> threads = new ArrayList<>();
        for (int i = 0; i < pending.size(); i++) {
            PriorityTask task = new PriorityTask(manager, pending.get(i));
            Thread thread = new Thread(task, "Priority-" + (i + 1));
            threads.add(thread);
            thread.start();
        }
        waitForAll(threads);
        ConsolePrinter.printMessage("All priorities recalculated. Pending incidents now:");
        ConsolePrinter.printIncidentList(manager.getPendingIncidents());
    }

    // Example 3: every pending incident gets its own team search
    private static void searchTeams(IncidentManager manager) {
        ArrayList<RescueIncident> pending = manager.getPendingIncidents();
        ConsolePrinter.printMessage("Starting " + pending.size() + " threads...");
        ArrayList<TeamSearchTask> tasks = new ArrayList<>();
        ArrayList<Thread> threads = new ArrayList<>();
        for (int i = 0; i < pending.size(); i++) {
            TeamSearchTask task = new TeamSearchTask(manager, pending.get(i));
            Thread thread = new Thread(task, "Search-" + (i + 1));
            tasks.add(task);
            threads.add(thread);
            thread.start();
        }
        waitForAll(threads);

        // all searches are finished, so it is safe to read their answers
        for (int i = 0; i < tasks.size(); i++) {
            TeamSearchTask task = tasks.get(i);
            ArrayList<RescueTeam> found = task.getSuggestedTeams();
            String teamIds = "";
            for (int j = 0; j < found.size(); j++) {
                if (j > 0) {
                    teamIds = teamIds + ", ";
                }
                teamIds = teamIds + found.get(j).getTeamId();
            }
            if (found.size() == 0) {
                teamIds = "no suitable team";
            }
            System.out.println("  " + task.getIncident().getIncidentId() + " -> " + teamIds);
        }
    }

    // join() makes the main thread wait until that thread has finished
    private static void waitForAll(ArrayList<Thread> threads) {
        for (int i = 0; i < threads.size(); i++) {
            try {
                threads.get(i).join();
            } catch (InterruptedException e) {
                ConsolePrinter.printMessage("Waiting was interrupted.");
            }
        }
    }
}