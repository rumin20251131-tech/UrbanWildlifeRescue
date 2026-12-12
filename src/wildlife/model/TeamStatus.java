
package wildlife.model;

/**
 * Availability statuses for rescue teams (Brief 2f).
 */
public enum TeamStatus {
    AVAILABLE("Available"),
    ASSIGNED("Assigned"),
    UNAVAILABLE("Unavailable");

    private final String displayName;

    TeamStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static TeamStatus fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Team status cannot be empty.");
        }
        String cleaned = value.trim().toUpperCase().replace(" ", "_");
        for (TeamStatus s : values()) {
            if (s.name().equals(cleaned) || s.displayName.equalsIgnoreCase(value.trim())) {
                return s;
            }
        }
        throw new IllegalArgumentException("Invalid team status: '" + value + "'.");
    }

    @Override
    public String toString() {
        return displayName;
    }
}
