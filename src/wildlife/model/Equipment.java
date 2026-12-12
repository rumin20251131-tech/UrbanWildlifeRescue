
package wildlife.model;

import java.util.Objects;

/**
 * Represents rescue equipment held by a RescueTeam (Aggregation part).
 */
public class Equipment {
    private String equipmentId;
    private String name;

    public Equipment(String equipmentId, String name) {
        this.equipmentId = (equipmentId == null || equipmentId.trim().isEmpty())
                ? "EQ-" + name.trim().toUpperCase().replace(" ", "_")
                : equipmentId.trim();
        this.name = name == null ? "" : name.trim();
    }

    public Equipment(String name) {
        this(null, name);
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Equipment)) return false;
        Equipment other = (Equipment) o;
        return name.equalsIgnoreCase(other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase());
    }

    @Override
    public String toString() {
        return name;
    }
}