package org.acme.incident;

import static io.quarkiverse.flow.dsl.FlowDSL.consumed;
import static io.quarkiverse.flow.dsl.FlowDSL.emitJson;
import static io.quarkiverse.flow.dsl.FlowDSL.function;
import static io.quarkiverse.flow.dsl.FlowDSL.listen;
import static io.quarkiverse.flow.dsl.FlowDSL.toOne;

import io.quarkiverse.flow.Flow;
import io.quarkiverse.flow.dsl.FlowWorkflowBuilder;
import io.serverlessworkflow.api.types.Workflow;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class IncidentApprovalWorkflow extends Flow {

    public static final String APPROVAL_REQUESTED = "org.acme.incident.approval.requested";
    public static final String APPROVAL_DECIDED = "org.acme.incident.approval.decided";

    @Override
    public Workflow descriptor() {
        return FlowWorkflowBuilder.workflow("incident-approval", "spikes")
                .tasks(
                        emitJson("requestApproval", APPROVAL_REQUESTED, IncidentRequest.class),
                        listen("waitForApproval",
                                toOne(consumed(APPROVAL_DECIDED)
                                        .extensionByInstanceId("flowinstanceid"))),
                        function("recordDecision", this::recordDecision, ApprovalDecision.class))
                .build();
    }

    private ApprovalResult recordDecision(ApprovalDecision decision) {
        return new ApprovalResult(
                decision.incidentId(),
                decision.approved() ? "APPROVED" : "REJECTED",
                decision.reviewer());
    }
}
