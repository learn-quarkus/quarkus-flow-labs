package dev.learnquarkus.flow;

public record AnalysisOutcome(
        TriagedIncident incident,
        IncidentAnalysis analysis,
        AnalysisStatus analysisStatus,
        AnalysisReviewReason analysisReviewReason) {
}
