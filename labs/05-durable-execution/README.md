# Stage 5: Recover a durable approval wait

**Target time:** 15 minutes

## Objective

Persist a workflow while it waits for human approval, force-restart the
application inside the same Quarkus dev-mode session, and prove that the
restored instance consumes its correlated callback and completes.

```text
requestApproval
        |
        v
waitForApproval  ---- Quarkus Flow JPA ----> PostgreSQL Dev Service
        |                                         |
        |        press s: application restarts    |
        |<------------- auto-restore -------------|
        v
validate and route the correlated decision
        |
        v
recordApprovalResult ---- Hibernate ORM ----> incident_review
```

Kafka and PostgreSQL are supplied automatically by Quarkus Dev Services
through Podman. The recovery walkthrough uses a deterministic AI substitute so
it makes no OpenAI request and costs nothing.

## Before you begin

Complete Stage 4, then start from the Stage 5 checkpoint:

```bash
git switch -c lab-stage-5 v1.0-lab-5-start
cd solution
./mvnw --version
podman info
```

Confirm that Maven reports Java 21 or newer and Podman is running. Pulling the
Kafka or PostgreSQL image for the first time is preflight work outside the
15-minute exercise.

## 1. Install the prepared persistence scaffold (4 minutes)

From the repository root, restore the persistence dependencies, Dev Services
configuration, REST interaction layer, deterministic recovery profile, result
store, and automated test from the completed checkpoint:

```bash
cd ..
git restore --source v1.0-lab-5-complete -- \
  solution/pom.xml \
  solution/src/main/resources/application.properties \
  solution/src/main/java/dev/learnquarkus/flow/IncidentRecoveryResource.java \
  solution/src/main/java/dev/learnquarkus/flow/IncidentReviewResult.java \
  solution/src/main/java/dev/learnquarkus/flow/IncidentReviewStore.java \
  solution/src/main/java/dev/learnquarkus/flow/PersistedIncidentReview.java \
  solution/src/main/java/dev/learnquarkus/flow/RecoveryIncidentAiService.java \
  solution/src/main/java/dev/learnquarkus/flow/WorkflowStarted.java \
  solution/src/test/java/dev/learnquarkus/flow/IncidentRecoveryResourceTest.java
cd solution
```

The important persistence settings are:

```properties
quarkus.application.name=quarkus-flow-labs-solution
quarkus.datasource.db-kind=postgresql
quarkus.hibernate-orm.schema-management.strategy=update
quarkus.flow.persistence.auto-restore=true
```

There is no datasource URL, username, or password. Their absence lets Dev
Services provision PostgreSQL. The stable application name lets Flow identify
which persisted instances belong to this application when it starts again.

Schema `update` is appropriate for this disposable learning environment. It is
not the production migration strategy for the later demo.

## 2. Make successful completion visible (3 minutes)

In `IncidentWorkflow.java`, inject `IncidentReviewStore` through the
constructor. Change both approval terminal tasks to continue to a shared task:

```java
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
```

Flow persistence owns the waiting workflow state. The separate
`incident_review` record is only an observable result proving that the restored
workflow continued through validation and routing after the restart.

## 3. Start one workflow and reach the durable wait (3 minutes)

Start Quarkus in the deterministic recovery profile:

```bash
./mvnw quarkus:dev -Dquarkus.profile=recovery
```

Keep that terminal running. In a second terminal, start a fictional incident:

```bash
curl --fail-with-body \
  --header 'Content-Type: application/json' \
  --data '{"incidentId":"INC-5001","service":"payments","summary":"Payment authorization failed repeatedly."}' \
  http://localhost:8080/recovery/incidents
```

Retain the returned `instanceId`. Wait until the dev-mode terminal shows that
the workflow reached `waitForApproval`. At that point Flow has saved the paused
instance in PostgreSQL.

## 4. Restart, resume, and verify (4 minutes)

In the dev-mode terminal, press `s`. This is a Quarkus dev-mode force restart,
not a shell command. Do not press `q` and do not start a new Maven process:
ending the session would normally stop its Dev Services.

After Quarkus reports that it is ready again, confirm that Flow restored the
same approval wait. Then replace `WORKFLOW_INSTANCE_ID` below with the value
returned earlier and publish the correlated decision:

```bash
curl --fail-with-body \
  --request POST \
  --header 'Content-Type: application/json' \
  --data '{"incidentId":"INC-5001","approved":true,"reviewer":"alice"}' \
  http://localhost:8080/recovery/approvals/WORKFLOW_INSTANCE_ID
```

Read the independently persisted result:

```bash
curl --fail-with-body \
  http://localhost:8080/recovery/reviews/INC-5001
```

The expected response is:

```json
{"incidentId":"INC-5001","approvalStatus":"APPROVED","reviewer":"alice"}
```

This proves that the wait survived the application restart, the callback found
the restored instance through `flowinstanceid`, domain validation ran, and the
approved branch completed.

## 5. Run the complete validation (1 minute)

Stop dev mode with `q`, then run:

```bash
./mvnw -B verify
```

The test suite uses deterministic AI and starts both Kafka and PostgreSQL
through Podman-backed Dev Services. It makes no OpenAI request.

## What you learned

Durability is part of the workflow boundary, not a retry around a Java method.
Quarkus Flow saves the paused instance, restores it under the same application
identity, and preserves the event correlation rule across an application
restart. Kafka carries the callback; PostgreSQL carries the waiting state.

The hands-on exercise deliberately demonstrates only an in-session application
restart. Full process or host recovery, controlled infrastructure lifecycle,
schema migrations, retries, and production delivery guarantees belong in the
pre-coded demo.

## Recovery checkpoint

Return to the repository root and compare the participant-authored workflow:

```bash
cd ..
git diff v1.0-lab-5-complete -- \
  solution/src/main/java/dev/learnquarkus/flow/IncidentWorkflow.java
```

No output means it matches. To restore it:

```bash
git restore --source v1.0-lab-5-complete -- \
  solution/src/main/java/dev/learnquarkus/flow/IncidentWorkflow.java
```

Then return to `solution/` and rerun `./mvnw -B verify`.
