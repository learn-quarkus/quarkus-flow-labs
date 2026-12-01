package dev.learnquarkus.flow;

public record TriagedIncident(
        String incidentId,
        String service,
        String summary,
        Severity severity,
        TriageRoute triageRoute) {
}
