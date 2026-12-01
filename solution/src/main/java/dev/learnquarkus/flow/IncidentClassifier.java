package dev.learnquarkus.flow;

import java.util.List;
import java.util.Locale;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class IncidentClassifier {

    private static final List<String> CRITICAL_SYMPTOMS = List.of(
            "unavailable", "failure", "failed");
    private static final List<String> HIGH_SYMPTOMS = List.of("slow", "latency");

    public ClassifiedIncident classify(Incident incident) {
        String summary = incident.summary().toLowerCase(Locale.ROOT);

        if (containsAny(summary, CRITICAL_SYMPTOMS)) {
            return new ClassifiedIncident(incident, Severity.CRITICAL);
        }
        if (containsAny(summary, HIGH_SYMPTOMS)) {
            return new ClassifiedIncident(incident, Severity.HIGH);
        }
        return new ClassifiedIncident(incident, Severity.MEDIUM);
    }

    private static boolean containsAny(String summary, List<String> symptoms) {
        return symptoms.stream().anyMatch(summary::contains);
    }
}
