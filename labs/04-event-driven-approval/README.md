# Stage 4: Add event-driven approval

**Target time:** 20 minutes

## Objective

Pause an incident workflow while an external reviewer decides whether to
approve the AI-assisted analysis, then resume the correct workflow instance
from a correlated Kafka CloudEvent.

Quarkus Flow owns the event boundary and makes the waiting state, correlation,
validation, and approval branches visible:

```text
accepted AI analysis
        |
        v
prepareApproval       Flow task adds its instance ID to the request
        |
        v
requestApproval       Flow emits a CloudEvent to Kafka
        |
        v
waitForApproval       Flow pauses for a correlated callback CloudEvent
        |
        v
validate decision     Java checks incident identity and reviewer
        |
        v
routeByApprovalDecision
       / \
 approved rejected
    |       |
    v       v
approvalAccepted  approvalRejected
```

This stage stops after recording the review result. It does not execute the
recommended runbook; durable execution and recovery are outside this lab.

## Before you begin

Complete Stage 3, then start from the Stage 4 checkpoint:

```bash
git switch -c lab-stage-4 v1.0-lab-4-start
cd solution
./mvnw --version
podman info
```

Confirm that Maven reports Java 21 or newer and Podman is running. Quarkus Dev
Services starts the Kafka broker, so you do not need to install Kafka or manage
a container manually. The first broker image pull can take several minutes;
do it before starting the 20-minute exercise.

This stage needs no OpenAI API key, outbound model access, or model cost. Its
deterministic AI substitute is retained from Stage 3.

## 1. Install the prepared event scaffolding (4 minutes)

From the repository root, restore the dependencies, configuration, event
records, Java validation service, and tests from the completed checkpoint:

```bash
cd ..
git restore --source v1.0-lab-4-complete -- \
  solution/pom.xml \
  solution/src/main/resources/application.properties \
  'solution/src/main/java/dev/learnquarkus/flow/Approval*' \
  solution/src/main/java/dev/learnquarkus/flow/IncidentApprovalService.java \
  solution/src/main/java/dev/learnquarkus/flow/InvalidApprovalDecisionException.java \
  solution/src/main/java/dev/learnquarkus/flow/ReviewedIncident.java \
  solution/src/test/java/dev/learnquarkus/flow/IncidentApprovalServiceTest.java \
  solution/src/test/java/dev/learnquarkus/flow/IncidentWorkflowApprovalTest.java
cd solution
```

The prepared code deliberately keeps infrastructure detail out of the timed
exercise:

- Quarkus Messaging and Dev Services provide Kafka through Podman.
- `ApprovalRequest` carries the analyzed incident and Flow instance ID.
- `ApprovalDecision` carries the incident ID, decision, and reviewer.
- `IncidentApprovalService` applies deterministic validation and builds the
  final reviewed state.
- The test harness acts as the external approver by observing requests and
  publishing callback CloudEvents.

Your work is the Flow orchestration in `IncidentWorkflow.java`.

## 2. Prepare and emit the approval request (5 minutes)

Add these static imports:

```java
import static io.quarkiverse.flow.dsl.FlowDSL.consumed;
import static io.quarkiverse.flow.dsl.FlowDSL.emitJson;
import static io.quarkiverse.flow.dsl.FlowDSL.listen;
import static io.quarkiverse.flow.dsl.FlowDSL.toOne;
import static io.quarkiverse.flow.dsl.FlowDSL.withInstanceId;
```

Add event-type constants and inject `IncidentApprovalService`:

```java
public static final String APPROVAL_REQUESTED =
        "org.acme.incident.approval.requested";
public static final String APPROVAL_DECIDED =
        "org.acme.incident.approval.decided";

private final IncidentApprovalService approvalService;
```

Extend the constructor accordingly. Then replace the terminal
`analysisReady` task with these tasks:

```java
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
```

`withInstanceId` makes the engine's routing identity explicit in a named task.
The external approver reads it from `ApprovalRequest.flowInstanceId` and copies
it to the callback CloudEvent's `flowinstanceid` extension.

## 3. Wait, correlate, and validate (6 minutes)

Append the listener after `requestApproval`:

```java
listen(
        "waitForApproval",
        toOne(consumed(APPROVAL_DECIDED)
                .extensionByInstanceId("flowinstanceid")))
        .outputAs(
                this::validateApprovalDecision,
                ApprovalDecision.class),
```

Add the callback method to the class:

```java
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
```

Import `TaskContextData` and `WorkflowContextData`. Flow uses the
`flowinstanceid` extension to select which paused instance resumes; Java then
uses `incidentId` to reject a decision for the wrong incident. These IDs have
different jobs and both checks are required.

## 4. Route the decision and test (5 minutes)

Append the visible decision branch:

```java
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
        ReviewedIncident.class).then(FlowDirectiveEnum.END),
function(
        "approvalRejected",
        approvalService::rejected,
        ApprovalReview.class,
        ReviewedIncident.class).then(FlowDirectiveEnum.END),
```

Keep `manualAnalysisReview` as a terminal task after these tasks. The earlier
`routeByAnalysisStatus` still sends invalid or unavailable AI results directly
there, bypassing approval.

Run the focused checks:

```bash
./mvnw -B \
  -Dtest=IncidentApprovalServiceTest,IncidentWorkflowApprovalTest \
  test
```

The workflow test starts two incidents, waits until both approval requests are
visible, and publishes opposite decisions in reverse order. It proves that
each callback resumes the intended instance and preserves its accepted
analysis. A brief `UNKNOWN_TOPIC_OR_PARTITION` message while Kafka creates its
topics is recoverable.

Finish with the complete validation:

```bash
./mvnw -B verify
```

## Event contract

The outbound CloudEvent type is
`org.acme.incident.approval.requested`. Its JSON data is an `ApprovalRequest`:

```json
{
  "flowInstanceId": "...",
  "incident": { "incidentId": "INC-4001", "analysisStatus": "ACCEPTED" }
}
```

The callback CloudEvent type is `org.acme.incident.approval.decided`. Its JSON
data is an `ApprovalDecision`, and its `flowinstanceid` extension repeats the
request's `flowInstanceId`:

```json
{
  "incidentId": "INC-4001",
  "approved": true,
  "reviewer": "alice"
}
```

Invalid or mismatched decisions fail validation; they are not silently applied
to another incident. Broker durability, retries, timeouts, and recovery policy
are intentionally deferred until a later stage.

## What you learned

Quarkus Flow can model an asynchronous human approval as more than a Java
method call. The workflow emits a typed integration event, enters a visible
waiting state, correlates a later callback to the correct instance, validates
the returned domain identity, and exposes approved and rejected transitions.

Java owns the event payloads and deterministic validation. Flow owns the task
sequence, pause and resume boundary, correlation rule, and branch selection.

## Recovery checkpoint

Return to the repository root and compare your participant-authored workflow:

```bash
cd ..
git diff v1.0-lab-4-complete -- \
  solution/src/main/java/dev/learnquarkus/flow/IncidentWorkflow.java
```

No output means it matches. To restore it:

```bash
git restore --source v1.0-lab-4-complete -- \
  solution/src/main/java/dev/learnquarkus/flow/IncidentWorkflow.java
```

Then return to `solution/` and rerun `./mvnw -B verify`.
