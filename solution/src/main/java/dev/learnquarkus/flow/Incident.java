package dev.learnquarkus.flow;

public record Incident(String incidentId, String service, String summary) {

    public Incident {
        incidentId = normalizeRequired(incidentId, "incidentId");
        service = normalizeRequired(service, "service");
        summary = normalizeRequired(summary, "summary");
    }

    private static String normalizeRequired(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.strip();
    }
}
