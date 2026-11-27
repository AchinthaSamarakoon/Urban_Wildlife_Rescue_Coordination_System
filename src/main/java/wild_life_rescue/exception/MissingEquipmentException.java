package wild_life_rescue.exception;

public class MissingEquipmentException extends RescueSystemException {
    public MissingEquipmentException(String message) {
        super(message);
    }

    public MissingEquipmentException(String message, Throwable cause) {
        super(message, cause);
    }
}