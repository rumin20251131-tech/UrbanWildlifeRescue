
package wildlife.exception;

/**
 * Thrown when an incident report has a null or blank location (Brief 6c).
 */
public class MissingLocationException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public MissingLocationException() {
        super("Incident location cannot be empty.");
    }
}