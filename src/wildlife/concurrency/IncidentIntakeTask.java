
package wildlife.concurrency;

import wildlife.exception.RescueSystemException;
import wildlife.model.AnimalCondition;
import wildlife.model.RescueIncident;
import wildlife.service.IncidentManager;

import java.util.List;

/**
 * Runnable task (Brief 7a): processes an incoming wildlife rescue report concurrently.
 */
public class IncidentIntakeTask implements Runnable {
    private final IncidentManager manager;
    private final String animalType;
    private final String species;
    private final String conditionText;
    private final String location;
    private final int animalCount;
    private final boolean immediateDanger;
    private final List<String> specialRequirements;
    private final String reporterContact;

    private RescueIncident createdIncident;

    public IncidentIntakeTask(IncidentManager manager,
                              String animalType,
                              String species,
                              String conditionText,
                              String location,
                              int animalCount,
                              boolean immediateDanger,
                              List<String> specialRequirements,
                              String reporterContact) {
        this.manager = manager;
        this.animalType = animalType;
        this.species = species;
        this.conditionText = conditionText;
        this.location = location;
        this.animalCount = animalCount;
        this.immediateDanger = immediateDanger;
        this.specialRequirements = specialRequirements;
        this.reporterContact = reporterContact;
    }

    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        try {
            AnimalCondition condition = AnimalCondition.fromString(conditionText);
            createdIncident = manager.reportIncident(
                    animalType, species, condition, location,
                    animalCount, immediateDanger, specialRequirements, reporterContact
            );
            System.out.printf("  [%s] Logged %s -> %s (Score: %d, %s)%n",
                    threadName, createdIncident.getIncidentId(), createdIncident.getAnimal(),
                    createdIncident.getPriorityScore(), createdIncident.getPriorityLevel());
        } catch (RescueSystemException e) {
            System.out.printf("  [%s] Rejected report (%s): %s%n", threadName, species, e.getMessage());
        }
    }

    public RescueIncident getCreatedIncident() {
        return createdIncident;
    }
}
