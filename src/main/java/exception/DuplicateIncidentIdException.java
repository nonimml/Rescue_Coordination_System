package exception;

public class DuplicateIncidentIdException extends InvalidIncidentException {
    public DuplicateIncidentIdException(String message) {
        super(message);
    }
}
