package dev.learnquarkus.flow;

import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;

@Alternative
@Priority(1)
@ApplicationScoped
class DeterministicIncidentAiService implements IncidentAiService {

    private IncidentAnalysis response;
    private RuntimeException failure;
    private TriagedIncident analyzedIncident;

    @Override
    public IncidentAnalysis analyze(TriagedIncident incident) {
        analyzedIncident = incident;
        if (failure != null) {
            throw failure;
        }
        return response;
    }

    void respondWith(IncidentAnalysis response) {
        this.response = response;
        failure = null;
    }

    void failWith(RuntimeException failure) {
        this.failure = failure;
        response = null;
    }

    TriagedIncident analyzedIncident() {
        return analyzedIncident;
    }

    void reset() {
        response = null;
        failure = null;
        analyzedIncident = null;
    }
}
