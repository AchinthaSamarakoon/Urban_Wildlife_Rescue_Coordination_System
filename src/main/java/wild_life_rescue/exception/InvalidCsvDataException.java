package wild_life_rescue.exception;

public class InvalidCsvDataException extends RescueSystemException {
    public InvalidCsvDataException(String message) {
        super(message);
    }

    public InvalidCsvDataException(String message, Throwable cause) {
        super(message, cause);
    }
}