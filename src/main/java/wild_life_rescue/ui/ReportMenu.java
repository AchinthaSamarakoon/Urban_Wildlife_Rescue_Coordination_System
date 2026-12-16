package wild_life_rescue.ui;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import wild_life_rescue.exception.FileOperationException;
import wild_life_rescue.io.FileManager;
import wild_life_rescue.service.IncidentManager;

public class ReportMenu {

    private static final String REPORT_PATH = "data/rescue_report.txt";

    private ReportMenu() {
    }

    //builds the rescue report, prints it in the console and saves the same lines into a text file
    public static void run(IncidentManager manager, FileManager fileManager) {
        ArrayList<String> report = buildReport(manager);
        for (int i = 0; i < report.size(); i++) {
            System.out.println(report.get(i));
        }
        try {
            fileManager.saveReport(REPORT_PATH, report);
            ConsolePrinter.printMessage("Report saved to " + REPORT_PATH);
        } catch (FileOperationException e) {
            ConsolePrinter.printError(e.getMessage());
        }
    }

    //makes every line of the report so the console and the file always match
    private static ArrayList<String> buildReport(IncidentManager manager) {
        ArrayList<String> report = new ArrayList<>();
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        addLines(report, ConsolePrinter.bannerLines("RESCUE REPORT - generated " + time));
        addLines(report, ConsolePrinter.bannerLines("PENDING INCIDENTS"));
        addLines(report, ConsolePrinter.incidentLines(manager.getPendingIncidents()));
        addLines(report, ConsolePrinter.bannerLines("COMPLETED INCIDENTS"));
        addLines(report, ConsolePrinter.incidentLines(manager.getCompletedIncidents()));
        addLines(report, ConsolePrinter.bannerLines("ASSIGNED INCIDENTS"));
        addLines(report, ConsolePrinter.incidentLines(manager.getAssignedIncidents()));

        int total = manager.getIncidents().size();
        int pending = manager.getPendingIncidents().size();
        int completed = manager.getCompletedIncidents().size();
        int assigned = manager.getAssignedIncidents().size();
        report.add("");
        report.add("  >> Total: " + total + "   Pending: " + pending + "   Completed: " + completed + "   Assigned: " + assigned);
        return report;
    }

    //adds every line of one list to the end of the report
    private static void addLines(ArrayList<String> report, ArrayList<String> extra) {
        for (int i = 0; i < extra.size(); i++) {
            report.add(extra.get(i));
        }
    }
}