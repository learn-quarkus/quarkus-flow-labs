package org.acme.incident;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkiverse.flow.Flow;
import io.serverlessworkflow.api.types.Workflow;

import static io.quarkiverse.flow.dsl.FlowDSL.function;
import static io.quarkiverse.flow.dsl.FlowWorkflowBuilder.workflow;

@ApplicationScoped
public class IncidentAnalysisFlow extends Flow {

    private final IncidentAnalysisService analysisService;

    public IncidentAnalysisFlow(IncidentAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @Override
    public Workflow descriptor() {
        return workflow("incident-analysis")
                .tasks(function(
                        "analyzeIncident",
                        analysisService::analyze,
                        IncidentContext.class,
                        IncidentAnalysis.class))
                .build();
    }
}
