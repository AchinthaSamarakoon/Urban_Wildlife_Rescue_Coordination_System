package wild_life_rescue.ui;

import wild_life_rescue.service.IncidentManager;

public class ReportMenu {

    private ReportMenu() {
    }

    //displays pending, completed and overall incident count
    public static void run(IncidentManager manager) {
        ConsolePrinter.printBanner("PENDING INCIDENTS");
        ConsolePrinter.printIncidentList(manager.getPendingIncidents());

        ConsolePrinter.printBanner("COMPLETED INCIDENTS");
        ConsolePrinter.printIncidentList(manager.getCompletedIncidents());

        int total = manager.getIncidents().size();
        int pending = manager.getPendingIncidents().size();
        int completed = manager.getCompletedIncidents().size();
        System.out.println();
        ConsolePrinter.printMessage("Total: " + total + "   Pending: " + pending + "   Completed: " + completed);
    }
}