
package wildlife.exception;

/**
 * Thrown when priority scoring receives invalid data such as unknown condition
 * or animal count below 1 (Brief 6b).
 */
public class InvalidPriorityDataException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public InvalidPriorityDataException(String message) {
        super("Invalid priority information: " + message);
    }
}