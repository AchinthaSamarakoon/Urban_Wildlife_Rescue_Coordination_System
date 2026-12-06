package wild_life_rescue.concurrent;

import wild_life_rescue.exception.RescueSystemException;
import wild_life_rescue.model.AnimalCondition;
import wild_life_rescue.model.AnimalType;
import wild_life_rescue.model.Reporter;
import wild_life_rescue.model.RescueIncident;
import wild_life_rescue.service.IncidentManager;
import wild_life_rescue.service.Validator;

//to process multiple reoprts at the same time
public class IncidentIntakeWorker implements Runnable{
    private IncidentManager manager;
    private String[] report;   // name, contact, animal type, condition, location, count, danger (yes/no), requirements

    public IncidentIntakeWorker(IncidentManager manager, String[] report) {
        this.manager = manager;
        this.report = report;
    }


    // run() is the code the thread executes when it is started
    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        try {
            // Checking the typed values only uses this worker's own data, so every thread can do it at once
            String name = Validator.textValidator(report[0], "Name");
            String contact = Validator.textValidator(report[1], "Contact");
            AnimalType type = Validator.animalTypeValidator(report[2]);
            AnimalCondition condition = Validator.animalConditionValidator(report[3]);
            String location = Validator.locationValidator(report[4]);
            int count = Validator.intvalidator(report[5], "Number of animals");
            boolean danger = Validator.polarValidator(report[6]);
            String requirements = report[7];
            Reporter reporter = new Reporter(name, contact, "Public");

            // The manager's list and ID counter are shared by all threads, so only ONE thread
            // at a time may be inside this block. The others wait here until it finishes.
            RescueIncident incident;
            synchronized (manager) {
                incident = manager.reportIncident(type, condition, location, count, danger, requirements, reporter);
            }
            System.out.println("  [" + threadName + "] saved " + incident.getIncidentId()
                    + " -> " + incident.getPriorityLevel() + " (score " + incident.getPriorityScore() + ")");
        } catch (RescueSystemException e) {
            System.out.println("  [" + threadName + "] report rejected: " + e.getMessage());
        }
    }


}

