package exception;

public class MissingEquipmentException extends InvalidTeamException {
    public MissingEquipmentException(String message) {
        super(message);
    }
}
