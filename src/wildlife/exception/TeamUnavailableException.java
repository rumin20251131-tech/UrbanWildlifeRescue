
package wildlife.exception;

/**
 * Thrown when attempting to assign a team that is Unavailable or at max workload (Brief 6h).
 */
public class TeamUnavailableException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public TeamUnavailableException(String teamId, String reason) {
        super("Team '" + teamId + "' cannot be assigned: " + reason);
    }
}