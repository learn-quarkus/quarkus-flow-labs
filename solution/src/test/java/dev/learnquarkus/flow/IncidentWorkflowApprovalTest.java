package dev.learnquarkus.flow;

import static java.time.Duration.ofSeconds;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

import jakarta.inject.Inject;

import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.quarkus.test.junit.QuarkusTest;
import io.serverlessworkflow.impl.WorkflowInstance;
import io.serverlessworkflow.impl.WorkflowModel;
import io.smallrye.mutiny.Multi;
import io.smallrye.reactive.messaging.ce.CloudEventMetadata;
import io.smallrye.reactive.messaging.ce.OutgoingCloudEventMetadata;

@QuarkusTest
class IncidentWorkflowApprovalTest {

    @Inject
    IncidentWorkflow workflow;

    @Inject
    DeterministicIncidentAiService aiService;

    @Inject
    ObjectMapper objectMapper;

    @Inject
    @Channel("flow-in-outgoing")
    Emitter<String> flowIn;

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
    void correlatesReverseOrderDecisionsToConcurrentWorkflowInstances() throws Exception {
        Map<String, String> instanceByIncident = new ConcurrentHashMap<>();
        CopyOnWriteArrayList<Throwable> observerFailures = new CopyOnWriteArrayList<>();

        var subscription = flowOut.subscribe().with(message -> {
            try {
                CloudEventMetadata<?> metadata = message
                        .getMetadata(CloudEventMetadata.class)
                        .orElseThrow();
                if (IncidentWorkflow.APPROVAL_REQUESTED.equals(metadata.getType())) {
                    ApprovalRequest request = objectMapper.readValue(
                            message.getPayload(), ApprovalRequest.class);
                    instanceByIncident.put(
                            request.incident().incidentId(),
                            request.flowInstanceId());
                }
                message.ack();
            } catch (Throwable failure) {
                observerFailures.add(failure);
                message.nack(failure);
            }
        });

        try {
            WorkflowInstance first = workflow.instance(new Incident(
                    "INC-4001",
                    "payments",
                    "Payment authorization failed repeatedly."));
            WorkflowInstance second = workflow.instance(new Incident(
                    "INC-4002",
                    "checkout",
                    "Checkout latency is above threshold."));

            CompletableFuture<WorkflowModel> firstResult = first.start();
            CompletableFuture<WorkflowModel> secondResult = second.start();
            firstResult.whenComplete((result, failure) -> {
                if (failure != null) {
                    observerFailures.add(failure);
                }
            });
            secondResult.whenComplete((result, failure) -> {
                if (failure != null) {
                    observerFailures.add(failure);
                }
            });

            await().atMost(ofSeconds(45)).untilAsserted(() -> {
                assertTrue(observerFailures.isEmpty());
                assertEquals(first.id(), instanceByIncident.get("INC-4001"));
                assertEquals(second.id(), instanceByIncident.get("INC-4002"));
                assertFalse(firstResult.isDone());
                assertFalse(secondResult.isDone());
            });

            emitDecision(second.id(), new ApprovalDecision("INC-4002", true, "bob"));
            emitDecision(first.id(), new ApprovalDecision("INC-4001", false, "alice"));

            ReviewedIncident secondOutput = secondResult
                    .get(45, TimeUnit.SECONDS)
                    .as(ReviewedIncident.class)
                    .orElseThrow();
            ReviewedIncident firstOutput = firstResult
                    .get(45, TimeUnit.SECONDS)
                    .as(ReviewedIncident.class)
                    .orElseThrow();

            assertEquals("INC-4002", secondOutput.incident().incidentId());
            assertEquals(ApprovalStatus.APPROVED, secondOutput.approvalStatus());
            assertEquals("bob", secondOutput.reviewer());
            assertEquals(AnalysisStatus.ACCEPTED,
                    secondOutput.incident().analysisStatus());

            assertEquals("INC-4001", firstOutput.incident().incidentId());
            assertEquals(ApprovalStatus.REJECTED, firstOutput.approvalStatus());
            assertEquals("alice", firstOutput.reviewer());
            assertEquals(AnalysisStatus.ACCEPTED,
                    firstOutput.incident().analysisStatus());
            assertTrue(observerFailures.isEmpty());
        } finally {
            subscription.cancel();
        }
    }

    private void emitDecision(
            String instanceId,
            ApprovalDecision decision) throws Exception {
        String payload = objectMapper.writeValueAsString(decision);
        OutgoingCloudEventMetadata<?> metadata = OutgoingCloudEventMetadata.builder()
                .withId(UUID.randomUUID().toString())
                .withSource(URI.create("test:/incident-approver"))
                .withType(IncidentWorkflow.APPROVAL_DECIDED)
                .withDataContentType("application/json")
                .withExtension("flowinstanceid", instanceId)
                .build();

        flowIn.send(Message.of(payload).addMetadata(metadata));
    }
}
