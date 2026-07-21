package antifraud.user.dto;

public record AccessRequest(String username, Operation operation) {

    public enum Operation {
        LOCK, UNLOCK;
    }
}
