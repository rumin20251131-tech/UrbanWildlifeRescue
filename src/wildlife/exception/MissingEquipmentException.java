
package wildlife.exception;

/**
 * Thrown when attempting to assign a team that lacks required equipment (Brief 6i).
 */
public class MissingEquipmentException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public MissingEquipmentException(String teamId, String missingEquipment) {
        super("Team '" + teamId + "' lacks required equipment: " + missingEquipment);
    }
}