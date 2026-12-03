package dev.learnquarkus.flow;

import java.util.List;

public record IncidentAnalysis(
        String analysisSummary,
        String probableCause,
        double confidence,
        IncidentRisk risk,
        List<String> evidence,
        String recommendedRunbook) {
}
