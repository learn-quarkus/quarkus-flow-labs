package dev.learnquarkus.flow;

public record IncidentReviewResult(
        String incidentId,
        ApprovalStatus approvalStatus,
        String reviewer) {
}
