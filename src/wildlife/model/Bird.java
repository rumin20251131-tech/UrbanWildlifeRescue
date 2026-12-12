
package wildlife.model;

/**
 * Concrete subclass of Animal representing urban birds (Inheritance + Polymorphism).
 */
public class Bird extends Animal {

    public Bird(String species) {
        super("Bird", species);
    }

    @Override
    public String getRequiredSkill() {
        return "Bird Handling";
    }

    @Override
    public String getHandlingNote() {
        return "Use avian net and padded carrier; check wings before transport.";
    }
}
