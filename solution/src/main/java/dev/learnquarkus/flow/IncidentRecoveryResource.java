package dev.learnquarkus.flow;

import java.net.URI;
import java.util.UUID;

import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Message;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.serverlessworkflow.impl.WorkflowInstance;
import io.smallrye.reactive.messaging.ce.OutgoingCloudEventMetadata;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/recovery")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class IncidentRecoveryResource {

    private final IncidentWorkflow workflow;
    private final IncidentReviewStore reviewStore;
    private final ObjectMapper objectMapper;
    private final Emitter<String> flowIn;

    public IncidentRecoveryResource(
            IncidentWorkflow workflow,
            IncidentReviewStore reviewStore,
            ObjectMapper objectMapper,
            @Channel("flow-in-outgoing") Emitter<String> flowIn) {
        this.workflow = workflow;
        this.reviewStore = reviewStore;
        this.objectMapper = objectMapper;
        this.flowIn = flowIn;
    }

    @POST
    @Path("/incidents")
    public Response start(Incident incident) {
        WorkflowInstance instance = workflow.instance(incident);
        instance.start();
        return Response.accepted(new WorkflowStarted(
                instance.id(), incident.incidentId())).build();
    }

    @POST
    @Path("/approvals/{instanceId}")
    public Response decide(
            @PathParam("instanceId") String instanceId,
            ApprovalDecision decision) throws Exception {
        String payload = objectMapper.writeValueAsString(decision);
        OutgoingCloudEventMetadata<?> metadata = OutgoingCloudEventMetadata.builder()
                .withId(UUID.randomUUID().toString())
                .withSource(URI.create("lab:/incident-approver"))
                .withType(IncidentWorkflow.APPROVAL_DECIDED)
                .withDataContentType("application/json")
                .withExtension("flowinstanceid", instanceId)
                .build();
        flowIn.send(Message.of(payload).addMetadata(metadata));
        return Response.accepted().build();
    }

    @GET
    @Path("/reviews/{incidentId}")
    public IncidentReviewResult review(
            @PathParam("incidentId") String incidentId) {
        return reviewStore.find(incidentId)
                .orElseThrow(NotFoundException::new);
    }
}
