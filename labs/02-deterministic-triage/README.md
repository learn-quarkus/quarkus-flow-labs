# Stage 2: Add deterministic incident triage

**Target time:** 15 minutes

## Objective

Classify an incident with transparent Java rules, invoke that classifier from a
named Quarkus Flow function task, and let a Flow switch route the incident by
severity.

At the end of this stage, the workflow preserves the incident fields and adds
one of these outcomes:

| Summary contains | Severity | Triage route |
|---|---|---|
| `unavailable`, `failure`, or `failed` | `CRITICAL` | `IMMEDIATE_RESPONSE` |
| `slow` or `latency` | `HIGH` | `PRIORITY_REVIEW` |
| none of those terms | `MEDIUM` | `MANUAL_REVIEW` |

Matching is case-insensitive. Critical terms are checked first, so they win
when a summary also contains a high-severity term.

## Before you begin

Complete Stage 1, then start from the prepared Stage 2 checkpoint:

```bash
git switch -c lab-stage-2 v1.0-lab-2-start
cd solution
./mvnw --version
```

Confirm that Maven reports Java 21 or newer. Podman is not used in this stage.

The start checkpoint already provides:

- the normalized `Incident` input record;
- critical, high, and fallback incident fixtures under `scenarios/incidents/`;
- Quarkus, Quarkus Flow, Jackson, and test configuration; and
- the completed Stage 1 workflow as the code to evolve.

Your hands-on work is the classifier and the Flow orchestration around it.

## 1. Install the prepared scaffolding (2 minutes)

The small state records, enums, and verification tests are supplied so you can
spend the lab on classification and Flow branching. Restore only that prepared
scaffolding from the completed checkpoint:

```bash
cd ..
git restore --source v1.0-lab-2-complete -- \
  solution/src/main/java/dev/learnquarkus/flow/ClassifiedIncident.java \
  solution/src/main/java/dev/learnquarkus/flow/Severity.java \
  solution/src/main/java/dev/learnquarkus/flow/TriageRoute.java \
  solution/src/main/java/dev/learnquarkus/flow/TriagedIncident.java \
  solution/src/test/java/dev/learnquarkus/flow/IncidentClassifierTest.java \
  solution/src/test/java/dev/learnquarkus/flow/IncidentWorkflowTest.java
cd solution
```

`ClassifiedIncident` is the typed state after classification.
`TriagedIncident` adds the selected route. The prepared tests exercise the
rules and all three workflow paths without making test transcription part of
the exercise.

## 2. Add the deterministic classifier (4 minutes)

Create
`src/main/java/dev/learnquarkus/flow/IncidentClassifier.java`:

```java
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
```

The classifier is a CDI bean with deterministic rules: the same normalized
incident always produces the same severity. Java owns that policy so it is
easy to read and test. It does not choose the workflow path.

## 3. Let Quarkus Flow orchestrate and branch (6 minutes)

Replace
`src/main/java/dev/learnquarkus/flow/IncidentWorkflow.java` with:

```java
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
```

This is the technology boundary to notice:

1. `classifyIncident` is a typed Flow function task that invokes the CDI bean.
2. `routeBySeverity` is a Flow switch, not a Java `if` that hides the route.
3. Each named route task updates workflow state and ends that branch.

The route names remain visible in the workflow definition and runtime logs.

## 4. Exercise all three routes (3 minutes)

Run the focused checks:

```bash
./mvnw -B -Dtest=IncidentClassifierTest,IncidentWorkflowTest test
```

The logs should show the named function, switch, and selected route tasks.
Exact JSON field order and generated workflow instance identifiers can vary.
The stable checkpoint is:

```text
payment-failure.json   -> CRITICAL -> IMMEDIATE_RESPONSE
checkout-latency.json -> HIGH     -> PRIORITY_REVIEW
inventory-mismatch.json -> MEDIUM -> MANUAL_REVIEW
Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Finish with the complete solution verification:

```bash
./mvnw -B verify
```

This also checks incident normalization and the Stage 1 foundation. No broker,
database, container, or external service is required.

## What you learned

Quarkus Flow can call typed Java behavior and keep orchestration explicit.
Java expresses a small, deterministic classification policy; the Flow
descriptor names the function, exposes the severity branch, runs the selected
route task, and returns the resulting workflow state.

This separation is intentional, but it is not a restriction against using
Quarkus Flow. The classifier is domain behavior; Flow owns when it runs and
which path follows. Later stages can replace or enrich domain decisions without
hiding the workflow structure.

## Recovery checkpoint

Return to the repository root and compare your implementation with the
completed Stage 2 checkpoint:

```bash
cd ..
git diff v1.0-lab-2-complete -- \
  solution/src/main/java/dev/learnquarkus/flow/IncidentClassifier.java \
  solution/src/main/java/dev/learnquarkus/flow/IncidentWorkflow.java \
  solution/src/test/java/dev/learnquarkus/flow/IncidentClassifierTest.java \
  solution/src/test/java/dev/learnquarkus/flow/IncidentWorkflowTest.java
```

No output means those files match. To restore the completed versions:

```bash
git restore --source v1.0-lab-2-complete -- \
  solution/src/main/java/dev/learnquarkus/flow/IncidentClassifier.java \
  solution/src/main/java/dev/learnquarkus/flow/IncidentWorkflow.java \
  solution/src/test/java/dev/learnquarkus/flow/IncidentClassifierTest.java \
  solution/src/test/java/dev/learnquarkus/flow/IncidentWorkflowTest.java
```

Then return to `solution/` and rerun `./mvnw -B verify`.
