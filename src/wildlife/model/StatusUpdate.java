
package wildlife.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Composition part owned exclusively by RescueIncident (RescueIncident *-- StatusUpdate).
 * Package-private constructor enforces that only classes in wildlife.model (RescueIncident)
 * can create StatusUpdate entries, matching the Week 11 / QuickMart composition pattern.
 */
public class StatusUpdate {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final IncidentStatus status;
    private final LocalDateTime timestamp;
    private final String note;
    private final RescueCoordinator updatedBy;

    StatusUpdate(IncidentStatus status, String note, RescueCoordinator updatedBy) {
        this.status = status;
        this.timestamp = LocalDateTime.now();
        this.note = (note == null) ? "" : note.trim();
        this.updatedBy = updatedBy;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getNote() {
        return note;
    }

    public RescueCoordinator getUpdatedBy() {
        return updatedBy;
    }

    @Override
    public String toString() {
        String actor = (updatedBy == null) ? "System" : updatedBy.getName();
        return "[" + timestamp.format(FORMATTER) + "] " + status + " - " + note + " (by " + actor + ")";
    }
}