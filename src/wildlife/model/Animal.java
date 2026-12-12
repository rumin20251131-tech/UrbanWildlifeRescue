
package wildlife.model;

/**
 * Abstract parent class (Abstraction + Generalization) for all reported wildlife.
 * Subclasses (Bird, Reptile, Mammal) provide polymorphic skill and handling details.
 */
public abstract class Animal {
    protected String animalType;
    protected String species;

    public Animal(String animalType, String species) {
        this.animalType = animalType;
        this.species = (species == null || species.trim().isEmpty()) ? animalType : species.trim();
    }

    /** Polymorphic: each animal category requires a specialised rescue skill. */
    public abstract String getRequiredSkill();

    /** Polymorphic: each animal category provides safe-handling guidance. */
    public abstract String getHandlingNote();

    public String getAnimalType() {
        return animalType;
    }

    public String getSpecies() {
        return species;
    }

    @Override
    public String toString() {
        return animalType + " (" + species + ")";
    }
}