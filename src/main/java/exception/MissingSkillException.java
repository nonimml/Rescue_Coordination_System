package exception;

public class MissingSkillException extends InvalidTeamException {
    public MissingSkillException(String message) {
        super(message);
    }
}
