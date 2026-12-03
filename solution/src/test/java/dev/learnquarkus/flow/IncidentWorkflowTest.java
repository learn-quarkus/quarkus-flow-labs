package dev.learnquarkus.flow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;

import jakarta.inject.Inject;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class IncidentWorkflowTest {

    @Inject
    IncidentWorkflow workflow;

    @Inject
    ObjectMapper objectMapper;

    @Inject
    DeterministicIncidentAiService aiService;

    @BeforeEach
    void configureManualAnalysisPath() throws IOException {
        Path fixture = Path.of(
                "..", "scenarios", "ai-analysis", "invalid-payment-analysis.json");
        aiService.reset();
        aiService.respondWith(objectMapper.readValue(fixture.toFile(), IncidentAnalysis.class));
    }

    @Test
    void routesCriticalIncidentsToImmediateResponse() throws IOException {
        assertRoute(
                "payment-failure.json",
                Severity.CRITICAL,
                TriageRoute.IMMEDIATE_RESPONSE);
    }

    @Test
    void routesHighIncidentsToPriorityReview() throws IOException {
        assertRoute(
                "checkout-latency.json",
                Severity.HIGH,
                TriageRoute.PRIORITY_REVIEW);
    }

    @Test
    void routesUnknownSymptomsToManualReview() throws IOException {
        assertRoute(
                "inventory-mismatch.json",
                Severity.MEDIUM,
                TriageRoute.MANUAL_REVIEW);
    }

    private void assertRoute(
            String fixture,
            Severity expectedSeverity,
            TriageRoute expectedRoute) throws IOException {
        Incident incident = loadIncident(fixture);

        AnalyzedIncident result = workflow.startInstance(incident)
                .await().atMost(Duration.ofSeconds(10))
                .as(AnalyzedIncident.class)
                .orElseThrow();

        assertEquals(incident.incidentId(), result.incidentId());
        assertEquals(incident.service(), result.service());
        assertEquals(incident.summary(), result.summary());
        assertEquals(expectedSeverity, result.severity());
        assertEquals(expectedRoute, result.triageRoute());
    }

    private Incident loadIncident(String fixture) throws IOException {
        Path scenario = Path.of("..", "scenarios", "incidents", fixture);
        Map<String, String> input = objectMapper.readValue(
                scenario.toFile(), new TypeReference<>() {
                });

        return new Incident(
                input.get("incidentId"),
                input.get("service"),
                input.get("summary"));
    }
}
