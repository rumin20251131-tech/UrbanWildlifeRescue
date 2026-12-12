
package wildlife.model;

/**
 * Concrete subclass of Animal representing urban mammals (Inheritance + Polymorphism).
 */
public class Mammal extends Animal {

    public Mammal(String species) {
        super("Mammal", species);
    }

    @Override
    public String getRequiredSkill() {
        return "Mammal Handling";
    }

    @Override
    public String getHandlingNote() {
        return "Use protective gloves and humane carrier; keep noise low to reduce stress.";
    }
}