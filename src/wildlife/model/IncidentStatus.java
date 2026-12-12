
package wildlife.model;

/**
 * Lifecycle statuses of a rescue incident matching UC01, UC06, UC07 and UC08.
 */
public enum IncidentStatus {
    PENDING_ASSIGNMENT("Pending Assignment"),
    ASSIGNED("Assigned"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed");

    private final String displayName;

    IncidentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static IncidentStatus fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Incident status cannot be empty.");
        }
        String cleaned = value.trim().toUpperCase().replace(" ", "_");
        for (IncidentStatus s : values()) {
            if (s.name().equals(cleaned) || s.displayName.equalsIgnoreCase(value.trim())) {
                return s;
            }
        }
        throw new IllegalArgumentException("Invalid incident status: '" + value + "'.");
    }

    @Override
    public String toString() {
        return displayName;
    }
}