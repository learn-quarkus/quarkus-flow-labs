package dev.learnquarkus.flow;

import static io.quarkiverse.flow.dsl.FlowDSL.caseDefault;
import static io.quarkiverse.flow.dsl.FlowDSL.caseOf;
import static io.quarkiverse.flow.dsl.FlowDSL.consumed;
import static io.quarkiverse.flow.dsl.FlowDSL.emitJson;
import static io.quarkiverse.flow.dsl.FlowDSL.function;
import static io.quarkiverse.flow.dsl.FlowDSL.listen;
import static io.quarkiverse.flow.dsl.FlowDSL.switchCase;
import static io.quarkiverse.flow.dsl.FlowDSL.toOne;
import static io.quarkiverse.flow.dsl.FlowDSL.withInstanceId;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkiverse.flow.Flow;
import io.quarkiverse.flow.dsl.configurers.FuncTaskConfigurer;
import io.quarkiverse.flow.dsl.FlowWorkflowBuilder;
import io.serverlessworkflow.api.types.FlowDirectiveEnum;
import io.serverlessworkflow.api.types.Workflow;
import io.serverlessworkflow.impl.TaskContextData;
import io.serverlessworkflow.impl.WorkflowContextData;

@ApplicationScoped
public class IncidentWorkflow extends Flow {

    public static final String APPROVAL_REQUESTED =
            "org.acme.incident.approval.requested";
    public static final String APPROVAL_DECIDED =
            "org.acme.incident.approval.decided";

    private final IncidentClassifier classifier;
    private final IncidentAnalysisService analysisService;
    private final IncidentApprovalService approvalService;
    private final IncidentReviewStore reviewStore;

    public IncidentWorkflow(
            IncidentClassifier classifier,
            IncidentAnalysisService analysisService,
            IncidentApprovalService approvalService,
            IncidentReviewStore reviewStore) {
        this.classifier = classifier;
        this.analysisService = analysisService;
        this.approvalService = approvalService;
        this.reviewStore = reviewStore;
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
                        routeTask("manualReview", TriageRoute.MANUAL_REVIEW),
                        function(
                                "requestAiAnalysis",
                                analysisService::requestAnalysis,
                                TriagedIncident.class,
                                AnalysisRequest.class),
                        function(
                                "validateAiAnalysis",
                                analysisService::validateAnalysis,
                                AnalysisRequest.class,
                                AnalysisOutcome.class),
                        switchCase(
                                "routeByAnalysisStatus",
                                caseOf(
                                        outcome -> outcome.analysisStatus() == AnalysisStatus.ACCEPTED,
                                        AnalysisOutcome.class)
                                        .then("analysisReady"),
                                caseDefault("manualAnalysisReview")),
                        function(
                                "analysisReady",
                                analysisService::analysisReady,
                                AnalysisOutcome.class,
                                AnalyzedIncident.class),
                        withInstanceId(
                                "prepareApproval",
                                approvalService::prepareRequest,
                                AnalyzedIncident.class,
                                ApprovalRequest.class),
                        emitJson(
                                "requestApproval",
                                APPROVAL_REQUESTED,
                                ApprovalRequest.class),
                        listen(
                                "waitForApproval",
                                toOne(consumed(APPROVAL_DECIDED)
                                        .extensionByInstanceId("flowinstanceid")))
                                .outputAs(
                                        this::validateApprovalDecision,
                                        ApprovalDecision.class),
                        switchCase(
                                "routeByApprovalDecision",
                                caseOf(
                                        review -> review.decision().approved(),
                                        ApprovalReview.class)
                                        .then("approvalAccepted"),
                                caseDefault("approvalRejected")),
                        function(
                                "approvalAccepted",
                                approvalService::approved,
                                ApprovalReview.class,
                                ReviewedIncident.class).then("recordApprovalResult"),
                        function(
                                "approvalRejected",
                                approvalService::rejected,
                                ApprovalReview.class,
                                ReviewedIncident.class).then("recordApprovalResult"),
                        function(
                                "recordApprovalResult",
                                reviewStore::record,
                                ReviewedIncident.class,
                                ReviewedIncident.class).then(FlowDirectiveEnum.END),
                        function(
                                "manualAnalysisReview",
                                analysisService::manualAnalysisRequired,
                                AnalysisOutcome.class,
                                AnalyzedIncident.class).then(FlowDirectiveEnum.END))
                .build();
    }

    private ApprovalReview validateApprovalDecision(
            ApprovalDecision decision,
            WorkflowContextData workflowContext,
            TaskContextData taskContext) {
        ApprovalRequest request = taskContext.input()
                .as(ApprovalRequest.class)
                .orElseThrow(() -> new InvalidApprovalDecisionException(
                        "Approval wait did not retain request state"));
        return approvalService.validateDecision(request, decision);
    }

    private static FuncTaskConfigurer routeTask(String taskName, TriageRoute route) {
        return tasks -> tasks.set(
                taskName,
                task -> task
                        .expr("${ . + { triageRoute: \"" + route + "\" } }")
                        .then("requestAiAnalysis"));
    }
}
