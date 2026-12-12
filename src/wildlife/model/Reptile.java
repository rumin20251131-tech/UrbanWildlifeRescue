
package wildlife.model;

/**
 * Concrete subclass of Animal representing urban reptiles (Inheritance + Polymorphism).
 */
public class Reptile extends Animal {

    public Reptile(String species) {
        super("Reptile", species);
    }

    @Override
    public String getRequiredSkill() {
        return "Reptile Handling";
    }

    @Override
    public String getHandlingNote() {
        return "Use snake hook and ventilated container; maintain safe handling distance.";
    }
}