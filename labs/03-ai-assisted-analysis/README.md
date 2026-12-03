# Stage 3: Add bounded AI-assisted analysis

**Target time:** 15 minutes

## Objective

Invoke a typed Quarkus LangChain4j AI Service from a named Quarkus Flow task,
validate the probabilistic result with deterministic Java policy, and make the
accepted and manual-analysis paths visible in the workflow.

AI adds an advisory summary, probable cause, confidence, risk, evidence, and a
runbook identifier. It cannot change the Stage 2 `severity` or `triageRoute`
and never executes a command.

```text
deterministic triage
        |
        v
requestAiAnalysis        Flow function task -> OpenAI boundary
        |
        v
validateAiAnalysis       Flow function task -> Java validation
        |
        v
routeByAnalysisStatus    Flow switch
       / \
 accepted invalid/unavailable
    |          |
    v          v
analysisReady  manualAnalysisReview
```

## Before you begin

Complete Stage 2, then start from the Stage 3 checkpoint:

```bash
git switch -c lab-stage-3 v1.0-lab-3-start
cd solution
./mvnw --version
```

Confirm that Maven reports Java 21 or newer. Podman is not used in this stage.

An OpenAI API key and outbound HTTPS access are required only for the optional
live model check. The required lab validation is deterministic and works
without a key, network access, or API charge.

## 1. Install the prepared scaffolding (2 minutes)

Restore the dependencies, configuration, typed state, validator, provider
adapter, deterministic substitute, and tests from the completed checkpoint:

```bash
cd ..
git restore --source v1.0-lab-3-complete -- \
  solution/pom.xml \
  solution/src/main/resources/application.properties \
  'solution/src/main/java/dev/learnquarkus/flow/Analysis*' \
  solution/src/main/java/dev/learnquarkus/flow/AnalyzedIncident.java \
  'solution/src/main/java/dev/learnquarkus/flow/IncidentAnalysis*' \
  solution/src/main/java/dev/learnquarkus/flow/IncidentRisk.java \
  solution/src/main/java/dev/learnquarkus/flow/InvalidIncidentAnalysisException.java \
  solution/src/test/java/dev/learnquarkus/flow/DeterministicIncidentAiService.java \
  solution/src/test/java/dev/learnquarkus/flow/DeterministicIncidentAiServiceTest.java \
  solution/src/test/java/dev/learnquarkus/flow/IncidentAnalysisValidatorTest.java \
  solution/src/test/java/dev/learnquarkus/flow/IncidentWorkflowAnalysisTest.java \
  solution/src/test/java/dev/learnquarkus/flow/LiveIncidentAnalysisProbe.java \
  solution/src/test/java/dev/learnquarkus/flow/LiveOpenAiModelSmokeTest.java
cd solution
```

The prepared `IncidentAnalysisService` translates provider failure into safe
status, invokes the validator, and builds final state. The tests provide valid,
invalid, refusal, and unavailable outcomes without calling OpenAI.

Your work is the AI contract and the visible Flow orchestration.

## 2. Define the bounded AI Service (4 minutes)

Create `src/main/java/dev/learnquarkus/flow/IncidentAiService.java`:

```java
package dev.learnquarkus.flow;

import jakarta.enterprise.context.ApplicationScoped;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import io.quarkiverse.langchain4j.RegisterAiService;

@ApplicationScoped
@RegisterAiService
@SystemMessage("""
        You are a cautious incident analyst. Analyze only the supplied fictional incident.
        Do not invent evidence. Return a hypothesis, never a confirmed diagnosis.
        Populate every response field. analysisSummary and probableCause must be non-blank.
        Evidence must contain at least one non-blank observation from the incident.
        Recommend a lowercase kebab-case runbook identifier, never a command or URL.
        Confidence is from 0.0 through 1.0. Risk is LOW, MEDIUM, HIGH, or CRITICAL.
        Do not change the deterministic severity or triage route.
        """)
public interface IncidentAiService {

    @UserMessage("""
            Analyze this incident and return the required structured response:
            {{incident}}
            """)
    IncidentAnalysis analyze(@V("incident") TriagedIncident incident);
}
```

Quarkus generates the implementation. Configuration selects `gpt-6-luna`,
the Responses API, and strict JSON Schema. The prompt bounds the model, but the
prepared Java validator remains authoritative for domain constraints.

## 3. Make analysis and fallback visible in Flow (6 minutes)

Replace `src/main/java/dev/learnquarkus/flow/IncidentWorkflow.java` with:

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
    private final IncidentAnalysisService analysisService;

    public IncidentWorkflow(
            IncidentClassifier classifier,
            IncidentAnalysisService analysisService) {
        this.classifier = classifier;
        this.analysisService = analysisService;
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
                                AnalyzedIncident.class).then(FlowDirectiveEnum.END),
                        function(
                                "manualAnalysisReview",
                                analysisService::manualAnalysisRequired,
                                AnalysisOutcome.class,
                                AnalyzedIncident.class).then(FlowDirectiveEnum.END))
                .build();
    }

    private static FuncTaskConfigurer routeTask(String taskName, TriageRoute route) {
        return tasks -> tasks.set(
                taskName,
                task -> task
                        .expr("${ . + { triageRoute: \"" + route + "\" } }")
                        .then("requestAiAnalysis"));
    }
}
```

Notice the ownership boundary:

1. Java owns provider failure translation and domain validation.
2. Flow owns when request and validation tasks run.
3. `routeByAnalysisStatus` exposes accepted and fallback paths.
4. Both paths preserve deterministic severity and routing.

## 4. Exercise accepted and fallback paths (3 minutes)

Run the deterministic checks:

```bash
./mvnw -B \
  -Dtest=IncidentAnalysisValidatorTest,IncidentWorkflowAnalysisTest \
  test
```

The stable result is:

```text
ACCEPTED    -> ANALYSIS_READY
INVALID     -> MANUAL_ANALYSIS_REQUIRED
UNAVAILABLE -> MANUAL_ANALYSIS_REQUIRED
Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Finish with the complete offline verification:

```bash
./mvnw -B verify
```

### Optional live check

This command makes one paid OpenAI request. Run it only when you intentionally
want to verify the live model:

```bash
LIVE_OPENAI_API_KEY="$OPENAI_API_KEY" \
./mvnw -B \
  -Dtest=LiveOpenAiModelSmokeTest \
  -Dgroups=live-openai \
  -Dtest.excluded.groups= \
  test
```

The test asserts only that a typed response passes Java validation. It does not
log the key or full model response.

## What you learned

Quarkus Flow can make a probabilistic boundary explicit and teachable. It
orders provider invocation and validation, exposes a status switch, and selects
the accepted or manual-analysis path. Java keeps deterministic policy and safe
failure translation outside the model.

Strict JSON Schema protects response shape. It does not prove that text is
non-blank, confidence is sensible, evidence is grounded, or a runbook ID is
safe. The post-mapping Java validator remains required.

## Recovery checkpoint

Return to the repository root and compare your two participant-authored files:

```bash
cd ..
git diff v1.0-lab-3-complete -- \
  solution/src/main/java/dev/learnquarkus/flow/IncidentAiService.java \
  solution/src/main/java/dev/learnquarkus/flow/IncidentWorkflow.java
```

No output means they match. To restore them:

```bash
git restore --source v1.0-lab-3-complete -- \
  solution/src/main/java/dev/learnquarkus/flow/IncidentAiService.java \
  solution/src/main/java/dev/learnquarkus/flow/IncidentWorkflow.java
```

Then return to `solution/` and rerun `./mvnw -B verify`.
