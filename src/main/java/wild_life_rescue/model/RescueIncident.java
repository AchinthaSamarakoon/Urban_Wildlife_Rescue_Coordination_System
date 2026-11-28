package wild_life_rescue.model;
import java.time.LocalDateTime;
import wild_life_rescue.exception.*;

public class RescueIncident {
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
                          String specialRequirements, Reporter reporter) throws RescueSystemException {
            if(incidentId == null||incidentId.isEmpty()){
                throw new RescueSystemException("Incident ID is required.");
            }
        if (animal == null) {
            throw new InvalidAnimalTypeException("Animal is required.");
        }
        if (location == null || location.isBlank()) {
            throw new MissingLocationException("Location is required to report an incident.");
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
        public void setPriority(int score, PriorityLevel level) throws InvalidPriorityException{
        if(level==null||score<=0){
            throw new InvalidPriorityException("Invalid priority level");
        }
        this.priorityScore = score;
        this.priorityLevel = level;
        }
}

