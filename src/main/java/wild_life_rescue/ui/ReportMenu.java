package wild_life_rescue.ui;

import wild_life_rescue.service.IncidentManager;

public class ReportMenu {

    private ReportMenu() {
    }

    //displays pending, completed, assigned and overall incident count
    public static void run(IncidentManager manager) {
        ConsolePrinter.printBanner("PENDING INCIDENTS");
        ConsolePrinter.printIncidentList(manager.getPendingIncidents());

        ConsolePrinter.printBanner("COMPLETED INCIDENTS");
        ConsolePrinter.printIncidentList(manager.getCompletedIncidents());

        ConsolePrinter.printBanner("ASSIGNED INCIDENTS");
        ConsolePrinter.printIncidentList(manager.getAssignedIncidents());


        int total = manager.getIncidents().size();
        int pending = manager.getPendingIncidents().size();
        int completed = manager.getCompletedIncidents().size();
        int assigned = manager.getAssignedIncidents().size();
        System.out.println();
        ConsolePrinter.printMessage("Total: " + total + "   Pending: " + pending + "   Completed: " + completed +  "   Assigned: " + assigned);
    }
}