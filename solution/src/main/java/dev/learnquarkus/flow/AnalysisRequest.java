package dev.learnquarkus.flow;

public record AnalysisRequest(
        TriagedIncident incident,
        IncidentAnalysis analysis,
        AnalysisReviewReason failureReason) {
}
