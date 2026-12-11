
package wildlife.exception;

/**
 * Thrown when a CSV row is malformed or contains unparseable values (Brief 6f).
 */
public class InvalidCsvDataException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public InvalidCsvDataException(String message) {
        super("Invalid CSV data: " + message);
    }
}