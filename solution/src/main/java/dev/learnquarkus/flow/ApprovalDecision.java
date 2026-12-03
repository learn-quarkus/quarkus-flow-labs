package dev.learnquarkus.flow;

public record ApprovalDecision(
        String incidentId,
        boolean approved,
        String reviewer) {
}
