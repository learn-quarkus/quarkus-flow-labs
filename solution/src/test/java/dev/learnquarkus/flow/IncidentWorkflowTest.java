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
