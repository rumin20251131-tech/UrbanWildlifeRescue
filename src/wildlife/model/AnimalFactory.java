
package wildlife.model;

import wildlife.exception.InvalidAnimalTypeException;

/**
 * Factory Pattern (Design Patterns handout): creates the matching Animal subclass
 * from a type string and throws InvalidAnimalTypeException for unsupported types (Brief 6a).
 */
public class AnimalFactory {

    public static Animal createAnimal(String animalType, String species) throws InvalidAnimalTypeException {
        if (animalType == null || animalType.trim().isEmpty()) {
            throw new InvalidAnimalTypeException(String.valueOf(animalType));
        }
        switch (animalType.trim().toLowerCase()) {
            case "bird":
                return new Bird(species);
            case "reptile":
                return new Reptile(species);
            case "mammal":
                return new Mammal(species);
            default:
                throw new InvalidAnimalTypeException(animalType);
        }
    }
}