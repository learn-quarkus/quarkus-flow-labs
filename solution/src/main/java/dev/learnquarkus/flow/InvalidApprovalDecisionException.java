package dev.learnquarkus.flow;

public class InvalidApprovalDecisionException extends RuntimeException {

    public InvalidApprovalDecisionException(String message) {
        super(message);
    }
}
