package org.acme.incident;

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
import java.net.URI;
import java.util.Map;
import java.util.UUID;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Message;

@Path("/spike")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class SpikeResource {

    private final IncidentApprovalWorkflow workflow;
    private final DecisionStore decisionStore;
    private final ObjectMapper objectMapper;
    private final Emitter<String> flowIn;

    SpikeResource(
            IncidentApprovalWorkflow workflow,
            DecisionStore decisionStore,
            ObjectMapper objectMapper,
            @Channel("flow-in-outgoing") Emitter<String> flowIn) {
        this.workflow = workflow;
        this.decisionStore = decisionStore;
        this.objectMapper = objectMapper;
        this.flowIn = flowIn;
    }

    @POST
    @Path("/incidents")
    public Response start(IncidentRequest request) {
        WorkflowInstance instance = workflow.instance(request);
        instance.start();
        return Response.accepted(Map.of("instanceId", instance.id())).build();
    }

    @POST
    @Path("/approvals/{instanceId}")
    public Response approve(@PathParam("instanceId") String instanceId,
            ApprovalDecision decision) throws Exception {
        String payload = objectMapper.writeValueAsString(decision);
        OutgoingCloudEventMetadata<?> metadata = OutgoingCloudEventMetadata.builder()
                .withId(UUID.randomUUID().toString())
                .withSource(URI.create("spike:/incident-approver"))
                .withType(IncidentApprovalWorkflow.APPROVAL_DECIDED)
                .withDataContentType("application/json")
                .withExtension("flowinstanceid", instanceId)
                .build();
        flowIn.send(Message.of(payload).addMetadata(metadata));
        return Response.accepted().build();
    }

    @GET
    @Path("/decisions/{incidentId}")
    public ApprovalResult decision(@PathParam("incidentId") String incidentId) {
        return decisionStore.find(incidentId).orElseThrow(NotFoundException::new);
    }
}
