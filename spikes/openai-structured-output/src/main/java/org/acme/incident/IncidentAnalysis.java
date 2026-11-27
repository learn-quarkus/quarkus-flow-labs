package org.acme.incident;

import java.util.List;

public record IncidentAnalysis(
        String summary,
        String probableCause,
        double confidence,
        IncidentRisk risk,
        List<String> evidence,
        String recommendedRunbook) {
}
