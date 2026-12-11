
package wildlife.exception;

/**
 * Thrown when a rescue team profile has invalid or incomplete details (Brief 6d).
 */
public class InvalidTeamException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public InvalidTeamException(String message) {
        super("Invalid team information: " + message);
    }
}