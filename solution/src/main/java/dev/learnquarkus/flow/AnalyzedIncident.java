package dev.learnquarkus.flow;

public record AnalyzedIncident(
        String incidentId,
        String service,
        String summary,
        Severity severity,
        TriageRoute triageRoute,
        IncidentAnalysis analysis,
        AnalysisStatus analysisStatus,
        AnalysisDisposition analysisDisposition,
        AnalysisReviewReason analysisReviewReason) {
}
