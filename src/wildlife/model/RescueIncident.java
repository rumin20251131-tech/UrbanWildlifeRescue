
package wildlife.model;

import wildlife.exception.InvalidPriorityDataException;
import wildlife.exception.MissingLocationException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a reported urban wildlife rescue incident (Brief Section 1).
 * Demonstrates Composition (creates and owns StatusUpdate history),
 * Realization (CsvRecord, Comparable), Association (Animal, RescueTeam),
 * and Thread-Safe ID Generation (AtomicInteger, QuickMart Step 10).
 */
public class RescueIncident implements CsvRecord, Comparable<RescueIncident> {
    private static final AtomicInteger idCounter = new AtomicInteger(100);

    private final String incidentId;
    private final Animal animal;
    private final AnimalCondition condition;
    private final String location;
    private final int animalCount;
    private final boolean immediateDanger;
    private final List<String> specialRequirements;
    private final String reporterContact;

    private int priorityScore;
    private PriorityLevel priorityLevel;
    private IncidentStatus status;
    private RescueTeam assignedTeam;
    private final List<StatusUpdate> statusHistory;

    /**
     * Constructor for a newly reported incident (UC01).
     * Automatically generates a unique ID and starts in PENDING_ASSIGNMENT status.
     */
    public RescueIncident(Animal animal,
                          AnimalCondition condition,
                          String location,
                          int animalCount,
                          boolean immediateDanger,
                          List<String> specialRequirements,
                          String reporterContact)
            throws MissingLocationException, InvalidPriorityDataException {
        this("INC" + idCounter.incrementAndGet(), animal, condition, location, animalCount,
                immediateDanger, specialRequirements, reporterContact,
                0, PriorityLevel.LOW, IncidentStatus.PENDING_ASSIGNMENT);
    }

    /**
     * Overloaded constructor for loading an existing incident from CSV.
     */
    public RescueIncident(String incidentId,
                          Animal animal,
                          AnimalCondition condition,
                          String location,
                          int animalCount,
                          boolean immediateDanger,
                          List<String> specialRequirements,
                          String reporterContact,
                          int priorityScore,
                          PriorityLevel priorityLevel,
                          IncidentStatus status)
            throws MissingLocationException, InvalidPriorityDataException {
        if (animal == null) {
            throw new IllegalArgumentException("Animal cannot be null.");
        }
        if (condition == null) {
            throw new InvalidPriorityDataException("Animal condition cannot be null.");
        }
        if (location == null || location.trim().isEmpty()) {
            throw new MissingLocationException();
        }
        if (animalCount < 1) {
            throw new InvalidPriorityDataException("Number of animals must be at least 1.");
        }

        this.incidentId = incidentId.trim();
        syncIdCounter(this.incidentId);

        this.animal = animal;
        this.condition = condition;
        this.location = location.trim();
        this.animalCount = animalCount;
        this.immediateDanger = immediateDanger;
        this.specialRequirements = new ArrayList<>();
        if (specialRequirements != null) {
            for (String req : specialRequirements) {
                if (req != null && !req.trim().isEmpty() && !req.trim().equalsIgnoreCase("None")) {
                    this.specialRequirements.add(req.trim());
                }
            }
        }
        this.reporterContact = (reporterContact == null || reporterContact.trim().isEmpty())
                ? "Not provided"
                : reporterContact.trim();
        this.priorityScore = priorityScore;
        this.priorityLevel = (priorityLevel == null) ? PriorityLevel.fromScore(priorityScore) : priorityLevel;
        this.status = (status == null) ? IncidentStatus.PENDING_ASSIGNMENT : status;
        this.statusHistory = new ArrayList<>();
        // Composition: StatusUpdate is created inside RescueIncident
        this.statusHistory.add(new StatusUpdate(this.status, "Incident recorded", null));
    }

    /** Ensures auto-generated IDs continue above any IDs loaded from CSV. */
    private static void syncIdCounter(String id) {
        if (id != null && id.toUpperCase().startsWith("INC")) {
            try {
                int numeric = Integer.parseInt(id.substring(3));
                idCounter.updateAndGet(current -> Math.max(current, numeric));
            } catch (NumberFormatException ignored) {
                // Non-numeric suffix: leave counter unchanged
            }
        }
    }

    public synchronized void setPriority(int score, PriorityLevel level) {
        this.priorityScore = score;
        this.priorityLevel = level;
    }

    /** Composition: creates a new StatusUpdate inside this incident whenever status changes. */
    public synchronized void updateStatus(IncidentStatus newStatus, String note, RescueCoordinator coordinator) {
        if (newStatus == null) {
            throw new IllegalArgumentException("New status cannot be null.");
        }
        this.status = newStatus;
        this.statusHistory.add(new StatusUpdate(newStatus, note, coordinator));
    }

    public synchronized void setAssignedTeam(RescueTeam team) {
        this.assignedTeam = team;
    }

    public String getIncidentId() {
        return incidentId;
    }

    public Animal getAnimal() {
        return animal;
    }

    public AnimalCondition getCondition() {
        return condition;
    }

    public String getLocation() {
        return location;
    }

    public int getAnimalCount() {
        return animalCount;
    }

    public boolean isImmediateDanger() {
        return immediateDanger;
    }

    public List<String> getSpecialRequirements() {
        return new ArrayList<>(specialRequirements);
    }

    public String getReporterContact() {
        return reporterContact;
    }

    public synchronized int getPriorityScore() {
        return priorityScore;
    }

    public synchronized PriorityLevel getPriorityLevel() {
        return priorityLevel;
    }

    public synchronized IncidentStatus getStatus() {
        return status;
    }

    public synchronized RescueTeam getAssignedTeam() {
        return assignedTeam;
    }

    public synchronized List<StatusUpdate> getStatusHistory() {
        return new ArrayList<>(statusHistory);
    }

    /** Orders incidents with Critical / highest priority score first (Brief Section 3). */
    @Override
    public int compareTo(RescueIncident other) {
        int scoreCompare = Integer.compare(other.getPriorityScore(), this.getPriorityScore());
        if (scoreCompare != 0) {
            return scoreCompare;
        }
        return this.incidentId.compareTo(other.incidentId);
    }

    @Override
    public synchronized String toCsvRow() {
        String reqText = specialRequirements.isEmpty() ? "None" : String.join(";", specialRequirements);
        String teamId = (assignedTeam == null) ? "NONE" : assignedTeam.getTeamId();
        return String.join(",",
                incidentId,
                animal.getAnimalType(),
                animal.getSpecies().replace(",", " "),
                condition.name(),
                location.replace(",", " "),
                String.valueOf(animalCount),
                immediateDanger ? "Yes" : "No",
                reqText.replace(",", " "),
                reporterContact.replace(",", " "),
                String.valueOf(priorityScore),
                priorityLevel.name(),
                status.name(),
                teamId
        );
    }

    @Override
    public synchronized String toString() {
        String teamLabel = (assignedTeam == null) ? "Unassigned" : assignedTeam.getTeamId();
        return String.format("%-7s | %-8s (%3d) | %-18s | %-10s | %-24s | %-18s | Team: %s",
                incidentId, priorityLevel, priorityScore, animal, condition,
                location.length() > 24 ? location.substring(0, 21) + "..." : location,
                status, teamLabel);
    }
}