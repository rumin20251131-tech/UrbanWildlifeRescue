
package wildlife.exception;

/**
 * Thrown when a reported or loaded animal type is not supported (Brief 6a).
 */
public class InvalidAnimalTypeException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public InvalidAnimalTypeException(String animalType) {
        super("Invalid animal type: '" + animalType + "'. Supported types: Bird, Reptile, Mammal.");
    }
}
