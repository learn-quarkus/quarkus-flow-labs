package dev.learnquarkus.flow;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class IncidentAnalysisValidator {

    public IncidentAnalysis validate(IncidentAnalysis analysis) {
        if (analysis == null) {
            throw invalid("analysis is missing");
        }
        requireText(analysis.analysisSummary(), "analysisSummary");
        requireText(analysis.probableCause(), "probableCause");
        if (!Double.isFinite(analysis.confidence())
                || analysis.confidence() < 0.0
                || analysis.confidence() > 1.0) {
            throw invalid("confidence must be between 0.0 and 1.0");
        }
        if (analysis.risk() == null) {
            throw invalid("risk is missing");
        }
        requireEvidence(analysis.evidence());
        requireText(analysis.recommendedRunbook(), "recommendedRunbook");
        if (!analysis.recommendedRunbook().matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
            throw invalid("recommendedRunbook must be a lowercase kebab-case identifier");
        }
        return analysis;
    }

    private static void requireEvidence(List<String> evidence) {
        if (evidence == null || evidence.isEmpty()
                || evidence.stream().anyMatch(IncidentAnalysisValidator::isBlank)) {
            throw invalid("evidence must contain at least one non-blank item");
        }
    }

    private static void requireText(String value, String field) {
        if (isBlank(value)) {
            throw invalid(field + " is missing");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static InvalidIncidentAnalysisException invalid(String message) {
        return new InvalidIncidentAnalysisException("Invalid incident analysis: " + message);
    }
}
