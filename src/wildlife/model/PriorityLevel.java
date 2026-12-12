
package wildlife.model;

/**
 * Priority categories for rescue incidents matching UC02 score bands (Brief 3).
 */
public enum PriorityLevel {
    CRITICAL("Critical"),
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low");

    private final String displayName;

    PriorityLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Maps a numeric score to its priority level:
     * Critical (>= 75), High (50-74), Medium (25-49), Low (< 25).
     */
    public static PriorityLevel fromScore(int score) {
        if (score >= 75) {
            return CRITICAL;
        } else if (score >= 50) {
            return HIGH;
        } else if (score >= 25) {
            return MEDIUM;
        } else {
            return LOW;
        }
    }

    @Override
    public String toString() {
        return displayName;
    }
}
