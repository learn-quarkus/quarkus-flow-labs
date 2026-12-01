package dev.learnquarkus.flow;

public record ClassifiedIncident(
        String incidentId,
        String service,
        String summary,
        Severity severity) {

    public ClassifiedIncident(Incident incident, Severity severity) {
        this(incident.incidentId(), incident.service(), incident.summary(), severity);
    }
}
