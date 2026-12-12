
package wildlife.model;

/**
 * Represents the Rescue Coordinator actor who manages team assignments and status updates.
 */
public class RescueCoordinator {
    private String coordinatorId;
    private String name;

    public RescueCoordinator(String coordinatorId, String name) {
        this.coordinatorId = coordinatorId;
        this.name = name;
    }

    public String getCoordinatorId() {
        return coordinatorId;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name + " (" + coordinatorId + ")";
    }
}