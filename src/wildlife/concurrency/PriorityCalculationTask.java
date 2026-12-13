
package wildlife.concurrency;

import wildlife.exception.InvalidPriorityDataException;
import wildlife.model.PriorityLevel;
import wildlife.model.RescueIncident;
import wildlife.service.PriorityCalculator;

/**
 * Runnable task (Brief 7b): calculates and updates an incident's priority score concurrently.
 */
public class PriorityCalculationTask implements Runnable {
    private final RescueIncident incident;
    private final PriorityCalculator calculator;

    public PriorityCalculationTask(RescueIncident incident, PriorityCalculator calculator) {
        this.incident = incident;
        this.calculator = calculator;
    }

    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        try {
            int score = calculator.calculateScore(incident);
            PriorityLevel level = calculator.classify(score);
            incident.setPriority(score, level);
            System.out.printf("  [%s] Assessed %s -> Score: %d (%s)%n",
                    threadName, incident.getIncidentId(), score, level);
        } catch (InvalidPriorityDataException e) {
            System.out.printf("  [%s] Priority error for %s: %s%n",
                    threadName, incident.getIncidentId(), e.getMessage());
        }
    }
}
