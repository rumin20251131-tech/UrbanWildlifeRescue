
package wildlife.model;

import wildlife.exception.InvalidAnimalTypeException;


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