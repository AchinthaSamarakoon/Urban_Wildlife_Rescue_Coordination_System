package wild_life_rescue.model;
import java.time.LocalDateTime;
import wild_life_rescue.exception.*;

public class RescueIncident implements CsvSerializable, Comparable<RescueIncident> {
    private String incidentId;
    private Animal animal;
    private AnimalCondition condition;
    private String location;
    private int numberOfAnimals;
    private boolean immediateDanger;
    private String specialRequirements;
    private Reporter reporter;
    private int priorityScore;
    private PriorityLevel priorityLevel;      // null until assessed
    private IncidentStatus status;
    private String assignedTeamId;            // null until assigned
    private LocalDateTime reportedAt;

    public RescueIncident(String incidentId, Animal animal, AnimalCondition condition,
                          String location, int numberOfAnimals, boolean immediateDanger,
                          String specialRequirements, Reporter reporter) throws RescueSystemException{
        if(incidentId == null||incidentId.isBlank()){
            throw new RescueSystemException("Incident ID is required.");
        }
        if (animal == null) {
            throw new InvalidAnimalTypeException("Animal is required.");
        }
        if (location == null || location.isBlank()) {
            throw new MissingLocationException("Location is required to report an incident.");
        }
        if (condition == null) {
            throw new InvalidPriorityException("Animal condition is required.");
        }
        if (numberOfAnimals < 1) {
            throw new InvalidPriorityException("Number of animals must be at least 1.");
        }

        this.incidentId = incidentId;
        this.animal = animal;
        this.condition = condition;
        this.location = location.trim();
        this.numberOfAnimals = numberOfAnimals;
        this.immediateDanger = immediateDanger;
        this.specialRequirements = specialRequirements;
        this.reporter = reporter;
        this.status = IncidentStatus.Assignment_Pending;
        this.reportedAt = LocalDateTime.now();
    }


    //getters

    public String getIncidentId() {return incidentId; }
    public Animal getAnimal() { return animal; }
    public AnimalCondition getCondition() { return condition; }
    public String getLocation() { return location; }
    public int getNumberOfAnimals() { return numberOfAnimals; }
    public boolean isImmediateDanger() { return immediateDanger; }
    public String getSpecialRequirements() { return specialRequirements; }
    public Reporter getReporter() { return reporter; }
    public int getPriorityScore() { return priorityScore; }
    public PriorityLevel getPriorityLevel() { return priorityLevel; }
    public IncidentStatus getStatus() { return status; }
    public String getAssignedTeamId() { return assignedTeamId; }
    public LocalDateTime getReportedAt() { return reportedAt; }




    //setters
    public void setAnimal(Animal animal) throws InvalidAnimalTypeException {
        if (animal == null) {
            throw new InvalidAnimalTypeException("Animal is required.");
        }
        this.animal = animal;
    }

    public void setCondition(AnimalCondition condition) throws InvalidPriorityException {
        if (condition == null) {
            throw new InvalidPriorityException("Animal condition is required.");
        }
        this.condition = condition;
    }

    public void setLocation(String location) throws MissingLocationException {
        if (location == null || location.isBlank()) {
            throw new MissingLocationException("Location is required to report an incident.");
        }
        this.location = location.trim();
    }

    public void setNumberOfAnimals(int numberOfAnimals) throws InvalidPriorityException {
        if (numberOfAnimals < 1) {
            throw new InvalidPriorityException("Number of animals must be at least 1.");
        }
        this.numberOfAnimals = numberOfAnimals;
    }

    public void setImmediateDanger(boolean immediateDanger) {
        this.immediateDanger = immediateDanger;
    }

    public void setSpecialRequirements(String specialRequirements) {
        this.specialRequirements = specialRequirements;
    }

    public void setPriority(int score, PriorityLevel level) throws InvalidPriorityException{
        if(level==null||score<=0){
            throw new InvalidPriorityException("Invalid priority level");
        }
        this.priorityScore = score;
        this.priorityLevel = level;
    }

    public void setStatus(IncidentStatus status){
        if(status != null){
            this.status = status;
        }
    }

    public void setReportedAt(LocalDateTime reportedAt){
        if(reportedAt != null){
            this.reportedAt = reportedAt;
        }
    }


    public void setAssignedTeamId(String assignedTeamId) {
        this.assignedTeamId = assignedTeamId;
    }






    //sorting

    //returns true if the incident should be handled first
    //a higher score comes should done first
    //if the score is simmilar the earlier report comes first

    public boolean isMoreUrgentThan(RescueIncident other){
        if(this.priorityScore > other.priorityScore){
            return true;
        }
        if(this.priorityScore < other.priorityScore){
            return false;
        }
        if(this.reportedAt.isBefore(other.reportedAt)){
            return true;
        }
        return false;
    }

    // turns the priority level into a number so levels can be compared: bigger = more urgent
    // an incident that is not assessed yet gets 0
    private int levelRank() {
        if (priorityLevel == PriorityLevel.Critical) {
            return 4;
        }
        if (priorityLevel == PriorityLevel.High) {
            return 3;
        }
        if (priorityLevel == PriorityLevel.Medium) {
            return 2;
        }
        if (priorityLevel == PriorityLevel.Low) {
            return 1;
        }
        return 0;
    }



    // tells Java how to put two incidents in order, used by Collections.sort.
// returns a negative number if this incident comes BEFORE the other one,
// a positive number if it comes AFTER, and 0 if they are equal.
// 1) a higher priority level comes first (all Critical before High, High before Medium...)
// 2) the same level: the higher score comes first
// 3) the same score: the earlier report comes first
    @Override
    public int compareTo(RescueIncident other) {
        int myRank = this.levelRank();
        int otherRank = other.levelRank();
        if (myRank > otherRank) {
            return -1;
        }
        if (myRank < otherRank) {
            return 1;
        }
        if (this.priorityScore > other.priorityScore) {
            return -1;
        }
        if (this.priorityScore < other.priorityScore) {
            return 1;
        }
        if (this.reportedAt.isBefore(other.reportedAt)) {
            return -1;
        }
        if (this.reportedAt.isAfter(other.reportedAt)) {
            return 1;
        }
        return 0;
    }





    // a comma inside the text would break the CSV columns, so it is replaced with a space.
    //its for the data that already has a comma included in the data
    // null becomes an empty text.
    private String clean(String text) {
        if (text == null) {
            return "";
        }
        return text.replace(",", " ").trim();
    }




    //converts the objects into a single comma separated format so it can bw saved to a file later
    @Override
    public String toCsvFormat() {
        String reporterName = "";
        String reporterContact = "";
        String reporterType = "";
        if (reporter != null) {
            reporterName = reporter.getName();
            reporterContact = reporter.getContactDetails();
            reporterType = reporter.getRepoterType();
        }
        String level = "";
        if (priorityLevel != null) {
            level = priorityLevel.name();
        }
        return clean(incidentId) + "," + animal.getAnimalType().name() + "," + condition.name() + ","
                + clean(location) + "," + numberOfAnimals + "," + immediateDanger + ","
                + clean(specialRequirements) + "," + clean(reporterName) + ","
                + clean(reporterContact) + "," + clean(reporterType) + ","
                + priorityScore + "," + level + "," + status.name() + ","
                + clean(assignedTeamId) + "," + reportedAt;
    }



}

