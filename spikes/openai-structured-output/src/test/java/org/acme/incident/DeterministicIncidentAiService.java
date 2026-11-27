package org.acme.incident;

import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;

@Alternative
@Priority(1)
@ApplicationScoped
class DeterministicIncidentAiService implements IncidentAiService {

    IncidentAnalysis response;
    IncidentContext analyzedIncident;

    @Override
    public IncidentAnalysis analyze(IncidentContext incident) {
        analyzedIncident = incident;
        return response;
    }

    void respondWith(IncidentAnalysis response) {
        this.response = response;
    }

    IncidentContext analyzedIncident() {
        return analyzedIncident;
    }

    void reset() {
        response = null;
        analyzedIncident = null;
    }
}
