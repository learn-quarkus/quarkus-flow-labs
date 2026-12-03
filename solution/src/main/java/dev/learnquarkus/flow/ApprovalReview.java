package dev.learnquarkus.flow;

public record ApprovalReview(
        AnalyzedIncident incident,
        ApprovalDecision decision) {
}
