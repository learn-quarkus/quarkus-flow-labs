package org.acme.incident;

public record ApprovalDecision(String incidentId, boolean approved, String reviewer) {
}
