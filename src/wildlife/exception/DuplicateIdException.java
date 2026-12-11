
package wildlife.exception;

/**
 * Thrown when adding an incident or team whose ID already exists (Brief 6e).
 */
public class DuplicateIdException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public DuplicateIdException(String entityType, String id) {
        super("Duplicate " + entityType + " ID: '" + id + "' already exists.");
    }
}