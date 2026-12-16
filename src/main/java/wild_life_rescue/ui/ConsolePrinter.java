package wild_life_rescue.ui;

import java.util.ArrayList;
import wild_life_rescue.model.*;

public class ConsolePrinter {

    private ConsolePrinter() {}

    public static void printBanner(String title) {
        ArrayList<String> lines = bannerLines(title);
        for (int i = 0; i < lines.size(); i++) {
            System.out.println(lines.get(i));
        }
    }

    public static void printMessage(String message) {
        System.out.println("  >> " + message);
    }


    public static void printIncidentList(ArrayList<RescueIncident> list) {
        ArrayList<String> lines = incidentLines(list);
        for (int i = 0; i < lines.size(); i++) {
            System.out.println(lines.get(i));
        }
    }


    public static void printSuggestedTeams(ArrayList<RescueTeam> list) {
        if (list.size() == 0) {
            printMessage("No suitable team is available for this incident.");
        } else {
            System.out.println("  Suggested teams (least busy first):");
            for (int i = 0; i < list.size(); i++) {
                RescueTeam team = list.get(i);
                System.out.println("  " + team.getTeamId() + "  workload "
                        + team.getCurrentWorkload() + "/" + team.getMaxSimultaneousIncidents());
            }
        }
    }



    //prints a summary of every rescue team
    public static void printTeams(ArrayList<RescueTeam> list) {
        if (list.size() == 0) {
            printMessage("No teams added yet.");
        } else {
            for (int i = 0; i < list.size(); i++) {
                RescueTeam team = list.get(i);
                System.out.println("  Team " + team.getTeamId() + " [" + team.getStatus() + "]"
                        + " workload " + team.getCurrentWorkload() + "/" + team.getMaxSimultaneousIncidents());
                System.out.println("     Animals   : " + team.getAnimalCategories());
                System.out.println("     Skills    : " + team.getSkills());
                String members = "";
                for (int j = 0; j < team.getMembers().size(); j++) {
                    TeamMember member = team.getMembers().get(j);
                    if (j > 0) {
                        members = members + ", ";
                    }
                    members = members + member.getName() + " (" + member.getMemberRole() + ")";
                }
                System.out.println("     Members   : " + members);
                String equipment = "";
                for (int j = 0; j < team.getEquipment().size(); j++) {
                    if (j > 0) {
                        equipment = equipment + ", ";
                    }
                    equipment = equipment + team.getEquipment().get(j).getName();
                }
                System.out.println("     Equipment : " + equipment);
            }
        }
    }


    //prints an error with a blank line before and after so the next question is easy to see
    public static void printError(String message) {
        System.out.println();
        System.out.println("  >> " + message);
        System.out.println();
    }



    public static ArrayList<String> bannerLines(String title) {
        ArrayList<String> lines = new ArrayList<>();
        lines.add("");
        lines.add("============================================================================================");
        lines.add("  " + title);
        lines.add("============================================================================================");
        return lines;
    }

    public static ArrayList<String> incidentLines(ArrayList<RescueIncident> list) {
        ArrayList<String> lines = new ArrayList<>();
        if (list.size() == 0) {
            lines.add("  >> No incidents to show.");
        } else {
            String header = String.format("%-8s %-9s %-10s %-9s %-6s %-18s %-19s",
                    "ID", "Animal", "Condition", "Priority", "Score", "Status", "Location");
            lines.add(header);
            for (int i = 0; i < list.size(); i++) {
                RescueIncident incident = list.get(i);
                String row = String.format("%-8s %-9s %-10s %-9s %-6d %-18s %-19s",
                        incident.getIncidentId(),
                        incident.getAnimal().getAnimalType(),
                        incident.getCondition(),
                        incident.getPriorityLevel(),
                        incident.getPriorityScore(),
                        incident.getStatus(),
                        incident.getLocation());
                lines.add(row);
            }
        }
        return lines;
    }

}
