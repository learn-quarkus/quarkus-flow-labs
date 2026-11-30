# Stage 1: Run your first incident workflow

**Target time:** 10 minutes

## Objective

Define a Quarkus Flow workflow with the Java DSL, execute it with a fictional incident, and inspect the completed workflow state.

At the end of this stage, the workflow preserves the incident input and adds:

```json
"triageStatus": "RECEIVED"
```

## Before you begin

You need:

- Git;
- OpenJDK 21 or newer, with `JAVA_HOME` configured; and
- a terminal and Java-capable editor.

Podman is not used in this stage. The repository already supplies:

- Maven 3.9.10 through `solution/mvnw`;
- the Quarkus 3.40.1.2 and Quarkus Flow 1.4.0 dependencies;
- the fictional incident in `scenarios/incidents/checkout-latency.json`; and
- the build and test configuration.

Start from the prepared checkpoint and enter the solution directory:

```bash
git switch -c lab-stage-1 v1.0-lab-start
cd solution
./mvnw --version
```

Confirm that Maven reports Java 21 or newer. The application continues to compile to Java 21 bytecode on newer JDKs.

## 1. Define the workflow (4 minutes)

Create `src/main/java/dev/learnquarkus/flow/IncidentWorkflow.java`:

```java
package dev.learnquarkus.flow;

import static io.quarkiverse.flow.dsl.FlowDSL.set;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkiverse.flow.Flow;
import io.quarkiverse.flow.dsl.FlowWorkflowBuilder;
import io.serverlessworkflow.api.types.Workflow;

@ApplicationScoped
public class IncidentWorkflow extends Flow {

    @Override
    public Workflow descriptor() {
        return FlowWorkflowBuilder.workflow("incident-triage")
                .tasks(set("${ . + { triageStatus: \"RECEIVED\" } }"))
                .build();
    }
}
```

`@ApplicationScoped` lets Quarkus discover the workflow. The descriptor names it `incident-triage` and defines one `set` task. The expression merges `triageStatus` into the current workflow data instead of replacing the incident fields.

## 2. Execute and inspect it in a test (4 minutes)

Create `src/test/java/dev/learnquarkus/flow/IncidentWorkflowTest.java`:

```java
package dev.learnquarkus.flow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.quarkus.test.junit.QuarkusTest;
import io.serverlessworkflow.impl.WorkflowModel;

@QuarkusTest
class IncidentWorkflowTest {

    private static final Path SCENARIO = Path.of(
            "..", "scenarios", "incidents", "checkout-latency.json");

    @Inject
    IncidentWorkflow workflow;

    @Inject
    ObjectMapper objectMapper;

    @Test
    void receivesTheCheckoutIncident() throws IOException {
        Map<String, Object> incident = objectMapper.readValue(
                SCENARIO.toFile(), new TypeReference<>() {
                });

        WorkflowModel result = workflow.instance(incident).start().join();
        Map<String, Object> output = result.asMap().orElseThrow();

        assertEquals("INC-1001", output.get("incidentId"));
        assertEquals("checkout", output.get("service"));
        assertEquals(
                "Checkout requests are responding more slowly than expected.",
                output.get("summary"));
        assertEquals("RECEIVED", output.get("triageStatus"));
    }
}
```

The test loads the shared incident, starts a workflow instance, waits for completion, and inspects its output. `incidentId` is the domain identifier; Quarkus Flow creates a separate workflow instance identifier at runtime.

## 3. Validate the stage (2 minutes)

Run the focused test from `solution/`:

```bash
./mvnw -B -Dtest=IncidentWorkflowTest test
```

Look for the registered workflow and completed task output:

```text
dev.learnquarkus.flow.IncidentWorkflow
output={"summary":"Checkout requests are responding more slowly than expected.","triageStatus":"RECEIVED","service":"checkout","incidentId":"INC-1001"}
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

JSON field order and the generated workflow instance identifier can vary. The field values and successful test result are the checkpoint.

## What you learned

Quarkus Flow owns workflow orchestration: it discovers the descriptor, creates an instance, runs its task, and returns the resulting state. This first workflow performs only a transparent state update. Deterministic policy and branching belong to Stage 2.

## Recovery checkpoint

Return to the repository root and compare your two files with the completed Stage 1 checkpoint:

```bash
cd ..
git diff v1.0-lab-1-complete -- \
  solution/src/main/java/dev/learnquarkus/flow/IncidentWorkflow.java \
  solution/src/test/java/dev/learnquarkus/flow/IncidentWorkflowTest.java
```

No output means the files match. If you want to restore the completed versions, run this command from the repository root:

```bash
git restore --source v1.0-lab-1-complete -- \
  solution/src/main/java/dev/learnquarkus/flow/IncidentWorkflow.java \
  solution/src/test/java/dev/learnquarkus/flow/IncidentWorkflowTest.java
```

Then return to `solution/` and rerun the focused test.
