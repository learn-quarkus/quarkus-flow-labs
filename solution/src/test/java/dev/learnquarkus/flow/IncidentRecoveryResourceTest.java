package dev.learnquarkus.flow;

import static io.restassured.RestAssured.given;
import static java.time.Duration.ofSeconds;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.quarkus.test.junit.QuarkusTest;
import io.smallrye.mutiny.Multi;
import io.smallrye.reactive.messaging.ce.CloudEventMetadata;
import io.smallrye.reactive.messaging.ce.IncomingCloudEventMetadata;
import jakarta.inject.Inject;

@QuarkusTest
class IncidentRecoveryResourceTest {

    @Inject
    DeterministicIncidentAiService aiService;

    @Inject
    ObjectMapper objectMapper;

    @Inject
    IncidentReviewStore reviewStore;

    @Inject
    @Channel("flow-out-incoming")
    Multi<Message<String>> flowOut;

    @BeforeEach
    void configureAcceptedAnalysis() throws IOException {
        Path fixture = Path.of(
                "..", "scenarios", "ai-analysis", "accepted-payment-analysis.json");
        aiService.reset();
        aiService.respondWith(objectMapper.readValue(fixture.toFile(), IncidentAnalysis.class));
    }

    @Test
    void exposesPersistedApprovalResult() {
        AtomicReference<ApprovalRequest> observedRequest = new AtomicReference<>();
        CopyOnWriteArrayList<Throwable> observerFailures = new CopyOnWriteArrayList<>();

        var subscription = flowOut.subscribe().with(message -> {
            try {
                CloudEventMetadata<?> metadata = message
                        .getMetadata(IncomingCloudEventMetadata.class)
                        .orElseThrow();
                if (IncidentWorkflow.APPROVAL_REQUESTED.equals(metadata.getType())) {
                    observedRequest.set(objectMapper.readValue(
                            message.getPayload(), ApprovalRequest.class));
                }
                message.ack();
            } catch (Throwable failure) {
                observerFailures.add(failure);
                message.nack(failure);
            }
        });

        try {
            WorkflowStarted started = given()
                    .contentType("application/json")
                    .body(new Incident(
                            "INC-5001",
                            "payments",
                            "Payment authorization failed repeatedly."))
                    .when()
                    .post("/recovery/incidents")
                    .then()
                    .statusCode(202)
                    .extract()
                    .as(WorkflowStarted.class);

            await().atMost(ofSeconds(45)).untilAsserted(() -> {
                assertTrue(observerFailures.isEmpty());
                assertNotNull(observedRequest.get());
                assertEquals(started.instanceId(),
                        observedRequest.get().flowInstanceId());
            });

            given()
                    .contentType("application/json")
                    .body(new ApprovalDecision("INC-5001", true, "alice"))
                    .when()
                    .post("/recovery/approvals/{instanceId}", started.instanceId())
                    .then()
                    .statusCode(202);

            await().atMost(ofSeconds(45)).untilAsserted(() ->
                    assertTrue(reviewStore.find("INC-5001").isPresent()));

            given()
                    .when()
                    .get("/recovery/reviews/INC-5001")
                    .then()
                    .statusCode(200)
                    .body("incidentId", equalTo("INC-5001"))
                    .body("approvalStatus", equalTo("APPROVED"))
                    .body("reviewer", equalTo("alice"));
            assertTrue(observerFailures.isEmpty());
        } finally {
            subscription.cancel();
        }
    }
}
