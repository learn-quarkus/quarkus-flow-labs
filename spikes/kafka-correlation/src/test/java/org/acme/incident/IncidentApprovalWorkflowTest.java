package org.acme.incident;

import static java.time.Duration.ofSeconds;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.junit.QuarkusTest;
import io.serverlessworkflow.impl.WorkflowInstance;
import io.serverlessworkflow.impl.WorkflowModel;
import io.smallrye.mutiny.Multi;
import io.smallrye.reactive.messaging.ce.CloudEventMetadata;
import io.smallrye.reactive.messaging.ce.OutgoingCloudEventMetadata;
import jakarta.inject.Inject;
import java.net.URI;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Message;
import org.junit.jupiter.api.Test;

@QuarkusTest
class IncidentApprovalWorkflowTest {

    @Inject
    IncidentApprovalWorkflow workflow;

    @Inject
    ObjectMapper objectMapper;

    @Inject
    @Channel("flow-in-outgoing")
    Emitter<String> flowIn;

    @Inject
    @Channel("flow-out-incoming")
    Multi<Message<String>> flowOut;

    @Test
    void correlatesOppositeDecisionsToTwoConcurrentInstances() throws Exception {
        Map<String, String> instanceByIncident = new ConcurrentHashMap<>();
        CopyOnWriteArrayList<Throwable> observerFailures = new CopyOnWriteArrayList<>();

        var subscription = flowOut.subscribe().with(message -> {
            try {
                CloudEventMetadata<?> metadata = message.getMetadata(CloudEventMetadata.class).orElseThrow();
                if (IncidentApprovalWorkflow.APPROVAL_REQUESTED.equals(metadata.getType())) {
                    IncidentRequest request = objectMapper.readValue(message.getPayload(), IncidentRequest.class);
                    String instanceId = metadata.getExtension("flowinstanceid").orElseThrow().toString();
                    instanceByIncident.put(request.incidentId(), instanceId);
                }
                message.ack();
            } catch (Throwable failure) {
                observerFailures.add(failure);
                message.nack(failure);
            }
        });

        try {
            WorkflowInstance first = workflow.instance(new IncidentRequest("INC-001", "Database pool exhausted"));
            WorkflowInstance second = workflow.instance(new IncidentRequest("INC-002", "Payment service timeout"));

            CompletableFuture<WorkflowModel> firstResult = first.start();
            CompletableFuture<WorkflowModel> secondResult = second.start();

            await().atMost(ofSeconds(30)).untilAsserted(() -> {
                assertThat(observerFailures).isEmpty();
                assertThat(instanceByIncident)
                        .containsEntry("INC-001", first.id())
                        .containsEntry("INC-002", second.id());
                assertThat(firstResult).isNotDone();
                assertThat(secondResult).isNotDone();
            });

            // Deliver callbacks in reverse order with opposite outcomes. The
            // flowinstanceid extension must route each event to only its target.
            emitDecision(second.id(), new ApprovalDecision("INC-002", true, "bob"));
            emitDecision(first.id(), new ApprovalDecision("INC-001", false, "alice"));

            ApprovalResult secondOutput = secondResult.get(30, TimeUnit.SECONDS)
                    .as(ApprovalResult.class).orElseThrow();
            ApprovalResult firstOutput = firstResult.get(30, TimeUnit.SECONDS)
                    .as(ApprovalResult.class).orElseThrow();

            assertThat(secondOutput)
                    .isEqualTo(new ApprovalResult("INC-002", "APPROVED", "bob"));
            assertThat(firstOutput)
                    .isEqualTo(new ApprovalResult("INC-001", "REJECTED", "alice"));
            assertThat(observerFailures).isEmpty();
        } finally {
            subscription.cancel();
        }
    }

    private void emitDecision(String instanceId, ApprovalDecision decision) throws Exception {
        String payload = objectMapper.writeValueAsString(decision);
        OutgoingCloudEventMetadata<?> metadata = OutgoingCloudEventMetadata.builder()
                .withId(UUID.randomUUID().toString())
                .withSource(URI.create("test:/incident-approver"))
                .withType(IncidentApprovalWorkflow.APPROVAL_DECIDED)
                .withDataContentType("application/json")
                .withExtension("flowinstanceid", instanceId)
                .build();

        flowIn.send(Message.of(payload).addMetadata(metadata));
    }
}
