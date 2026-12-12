
package wildlife.model;

import wildlife.exception.InvalidPriorityDataException;

/**
 * Represents the physical condition of a reported animal (Brief 1b).
 */
public enum AnimalCondition {
    INJURED("Injured"),
    TRAPPED("Trapped"),
    ABANDONED("Abandoned"),
    DISPLACED("Displaced");

    private final String displayName;

    AnimalCondition(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static AnimalCondition fromString(String value) throws InvalidPriorityDataException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidPriorityDataException("Animal condition cannot be empty.");
        }
        String cleaned = value.trim().toUpperCase().replace(" ", "_");
        for (AnimalCondition c : values()) {
            if (c.name().equals(cleaned) || c.displayName.equalsIgnoreCase(value.trim())) {
                return c;
            }
        }
        throw new InvalidPriorityDataException("Unknown animal condition: '" + value + "'.");
    }

    @Override
    public String toString() {
        return displayName;
    }
}