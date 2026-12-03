package dev.learnquarkus.flow;

public record ReviewedIncident(
        AnalyzedIncident incident,
        ApprovalStatus approvalStatus,
        String reviewer) {
}
