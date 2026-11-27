package wild_life_rescue.exception;

public class InvalidPriorityException extends RescueSystemException {
    public InvalidPriorityException(String message) {
        super(message);
    }

    public InvalidPriorityException(String message, Throwable cause) {
        super(message, cause);
    }
}