package org.acme.incident;

public class InvalidIncidentAnalysisException extends RuntimeException {

    public InvalidIncidentAnalysisException(String message) {
        super(message);
    }
}
