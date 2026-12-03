package dev.learnquarkus.flow;

import java.util.List;

import io.quarkus.arc.profile.IfBuildProfile;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;

@Alternative
@Priority(1)
@ApplicationScoped
@IfBuildProfile("recovery")
public class RecoveryIncidentAiService implements IncidentAiService {

    @Override
    public IncidentAnalysis analyze(TriagedIncident incident) {
        return new IncidentAnalysis(
                "Deterministic analysis for the recovery walkthrough.",
                "The fictional service is experiencing the reported symptom.",
                0.90,
                IncidentRisk.LOW,
                List.of(incident.summary()),
                "inspect-service-health");
    }
}
