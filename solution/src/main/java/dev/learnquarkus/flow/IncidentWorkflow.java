package dev.learnquarkus.flow;

import static io.quarkiverse.flow.dsl.FlowDSL.caseDefault;
import static io.quarkiverse.flow.dsl.FlowDSL.caseOf;
import static io.quarkiverse.flow.dsl.FlowDSL.function;
import static io.quarkiverse.flow.dsl.FlowDSL.switchCase;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkiverse.flow.Flow;
import io.quarkiverse.flow.dsl.configurers.FuncTaskConfigurer;
import io.quarkiverse.flow.dsl.FlowWorkflowBuilder;
import io.serverlessworkflow.api.types.FlowDirectiveEnum;
import io.serverlessworkflow.api.types.Workflow;

@ApplicationScoped
public class IncidentWorkflow extends Flow {

    private final IncidentClassifier classifier;

    public IncidentWorkflow(IncidentClassifier classifier) {
        this.classifier = classifier;
    }

    @Override
    public Workflow descriptor() {
        return FlowWorkflowBuilder.workflow("incident-triage")
                .tasks(
                        function(
                                "classifyIncident",
                                classifier::classify,
                                Incident.class,
                                ClassifiedIncident.class),
                        switchCase(
                                "routeBySeverity",
                                caseOf(
                                        incident -> incident.severity() == Severity.CRITICAL,
                                        ClassifiedIncident.class)
                                        .then("immediateResponse"),
                                caseOf(
                                        incident -> incident.severity() == Severity.HIGH,
                                        ClassifiedIncident.class)
                                        .then("priorityReview"),
                                caseDefault("manualReview")),
                        routeTask("immediateResponse", TriageRoute.IMMEDIATE_RESPONSE),
                        routeTask("priorityReview", TriageRoute.PRIORITY_REVIEW),
                        routeTask("manualReview", TriageRoute.MANUAL_REVIEW))
                .build();
    }

    private static FuncTaskConfigurer routeTask(String taskName, TriageRoute route) {
        return tasks -> tasks.set(
                taskName,
                task -> task
                        .expr("${ . + { triageRoute: \"" + route + "\" } }")
                        .then(FlowDirectiveEnum.END));
    }
}
