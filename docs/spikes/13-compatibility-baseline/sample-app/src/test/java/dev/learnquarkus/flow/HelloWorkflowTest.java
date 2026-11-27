package dev.learnquarkus.flow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.serverlessworkflow.impl.WorkflowModel;

@QuarkusTest
class HelloWorkflowTest {

    @Inject
    HelloWorkflow workflow;

    @Test
    void producesExpectedMessage() {
        WorkflowModel result = workflow.instance(Map.of()).start().join();

        assertEquals(
                "hello from Quarkus Flow",
                result.asMap().orElseThrow().get("message"));
    }
}
