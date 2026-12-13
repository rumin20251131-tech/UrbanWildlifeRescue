
package wildlife.service;

import wildlife.exception.InvalidPriorityDataException;
import wildlife.model.AnimalCondition;
import wildlife.model.PriorityLevel;
import wildlife.model.RescueIncident;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


 //Stateless priority calculator//

public class PriorityCalculator {

    private static final List<String> HIGH_RISK_KEYWORDS = Arrays.asList(
            "highway", "road", "traffic", "rooftop", "roof", "powerline",
            "electrical", "wire", "river", "drain", "canal", "construction", "overpass"
    );

    private static final List<String> MEDIUM_RISK_KEYWORDS = Arrays.asList(
            "market", "school", "station", "building", "street", "commercial", "mall", "car park"
    );

    public int scoreCondition(AnimalCondition condition) throws InvalidPriorityDataException {
        if (condition == null) {
            throw new InvalidPriorityDataException("Animal condition is missing.");
        }
        switch (condition) {
            case INJURED:
                return 35;
            case TRAPPED:
                return 30;
            case ABANDONED:
                return 20;
            case DISPLACED:
                return 10;
            default:
                throw new InvalidPriorityDataException("Unsupported condition: " + condition);
        }
    }

    public int scoreImmediateDanger(boolean immediateDanger) {
        return immediateDanger ? 30 : 0;
    }

    public int scoreAnimalCount(int count) throws InvalidPriorityDataException {
        if (count < 1) {
            throw new InvalidPriorityDataException("Number of animals must be at least 1.");
        }
        if (count == 1) {
            return 5;
        } else if (count <= 3) {
            return 10;
        } else if (count <= 5) {
            return 15;
        } else {
            return 20;
        }
    }


    public int scoreLocationRisk(String location) throws InvalidPriorityDataException {
        if (location == null || location.trim().isEmpty()) {
            throw new InvalidPriorityDataException("Location is missing.");
        }
        String lower = location.toLowerCase();
        for (String keyword : HIGH_RISK_KEYWORDS) {
            if (lower.contains(keyword)) {
                return 15;
            }
        }
        for (String keyword : MEDIUM_RISK_KEYWORDS) {
            if (lower.contains(keyword)) {
                return 10;
            }
        }
        return 5;
    }

    /** Calculates total priority score (0-100) for a single incident. */
    public int calculateScore(RescueIncident incident) throws InvalidPriorityDataException {
        if (incident == null) {
            throw new InvalidPriorityDataException("Incident cannot be null.");
        }
        int total = scoreCondition(incident.getCondition())
                + scoreImmediateDanger(incident.isImmediateDanger())
                + scoreAnimalCount(incident.getAnimalCount())
                + scoreLocationRisk(incident.getLocation());
        return Math.min(100, Math.max(0, total));
    }

    /**
     * Scores all 4 factors concurrently using separate start() and join() loops,
     * directly matching the fork/join bar in UC02 Activity Diagram.
     */
    public int calculateScoreConcurrently(RescueIncident incident) throws InvalidPriorityDataException {
        if (incident == null) {
            throw new InvalidPriorityDataException("Incident cannot be null.");
        }
        if (incident.getCondition() == null || incident.getAnimalCount() < 1
                || incident.getLocation() == null || incident.getLocation().trim().isEmpty()) {
            throw new InvalidPriorityDataException("Incomplete priority fields on incident.");
        }

        int[] factorScores = new int[4];
        List<Thread> workers = new ArrayList<>();

        workers.add(new Thread(() -> {
            try {
                factorScores[0] = scoreCondition(incident.getCondition());
            } catch (InvalidPriorityDataException ignored) { }
        }, "Score-Condition"));

        workers.add(new Thread(() ->
                factorScores[1] = scoreImmediateDanger(incident.isImmediateDanger()),
                "Score-Danger"));

        workers.add(new Thread(() -> {
            try {
                factorScores[2] = scoreAnimalCount(incident.getAnimalCount());
            } catch (InvalidPriorityDataException ignored) { }
        }, "Score-Count"));

        workers.add(new Thread(() -> {
            try {
                factorScores[3] = scoreLocationRisk(incident.getLocation());
            } catch (InvalidPriorityDataException ignored) { }
        }, "Score-Location"));

        // Separate start() and join() loops
        for (Thread t : workers) {
            t.start();
        }
        for (Thread t : workers) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        int total = factorScores[0] + factorScores[1] + factorScores[2] + factorScores[3];
        return Math.min(100, Math.max(0, total));
    }

    public PriorityLevel classify(int score) {
        return PriorityLevel.fromScore(score);
    }

    /** Evaluates and records both score and PriorityLevel directly on the incident. */
    public PriorityLevel assessIncident(RescueIncident incident) throws InvalidPriorityDataException {
        int score = calculateScore(incident);
        PriorityLevel level = classify(score);
        incident.setPriority(score, level);
        return level;
    }
}
