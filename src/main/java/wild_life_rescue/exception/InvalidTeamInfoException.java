package wild_life_rescue.exception;

public class InvalidTeamInfoException extends RescueSystemException {
    public InvalidTeamInfoException(String message) {
        super(message);
    }

    public InvalidTeamInfoException(String message, Throwable cause) {
        super(message, cause);
    }
}