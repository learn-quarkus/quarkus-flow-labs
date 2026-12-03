package dev.learnquarkus.flow;

public record ApprovalRequest(
        String flowInstanceId,
        AnalyzedIncident incident) {
}
