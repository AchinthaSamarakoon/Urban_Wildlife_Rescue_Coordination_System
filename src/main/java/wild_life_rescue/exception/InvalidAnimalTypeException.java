package wild_life_rescue.exception;

public class InvalidAnimalTypeException extends RescueSystemException {
    public InvalidAnimalTypeException(String message) {
        super(message);
    }

    public InvalidAnimalTypeException(String message, Throwable cause) {
        super(message, cause);
    }
}