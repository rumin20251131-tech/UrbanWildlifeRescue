package wildlife.exception;

/**
 * Base checked exception for all domain and validation errors in the
 * Urban Wildlife Rescue Coordination System.
 */
public class RescueSystemException extends Exception {
    private static final long serialVersionUID = 1L;

    public RescueSystemException(String message) {
        super(message);
    }
}