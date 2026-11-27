package org.acme.incident;

public record ApprovalResult(String incidentId, String status, String reviewer) {
}
