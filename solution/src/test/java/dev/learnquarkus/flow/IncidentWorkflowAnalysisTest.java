package dev.learnquarkus.flow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;

import jakarta.inject.Inject;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import dev.langchain4j.exception.ContentFilteredException;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class IncidentWorkflowAnalysisTest {

    @Inject
    IncidentWorkflow workflow;

    @Inject
    DeterministicIncidentAiService aiService;

    @Inject
    IncidentAnalysisService analysisService;

    @Inject
    ObjectMapper objectMapper;

    @BeforeEach
    void resetAiService() {
        aiService.reset();
    }

    @Test
    void acceptsValidatedAnalysisWithoutChangingDeterministicTriage() throws IOException {
        IncidentAnalysis analysis = loadAnalysis("accepted-payment-analysis.json");
        aiService.respondWith(analysis);
        TriagedIncident incident = new TriagedIncident(
                "INC-2001",
                "payments",
                "Payment authorization failed repeatedly.",
                Severity.CRITICAL,
                TriageRoute.IMMEDIATE_RESPONSE);
        AnalysisOutcome outcome = analysisService.validateAnalysis(
                analysisService.requestAnalysis(incident));
        AnalyzedIncident result = analysisService.analysisReady(outcome);
        assertPreservedCriticalTriage(result);
        assertEquals(analysis, result.analysis());
        assertEquals(AnalysisStatus.ACCEPTED, result.analysisStatus());
        assertEquals(AnalysisDisposition.ANALYSIS_READY, result.analysisDisposition());
        assertNull(result.analysisReviewReason());
    }

    @Test
    void routesDomainInvalidAnalysisToManualReview() throws IOException {
        aiService.respondWith(loadAnalysis("invalid-payment-analysis.json"));
        AnalyzedIncident result = startPaymentIncident();
        assertPreservedCriticalTriage(result);
        assertNull(result.analysis());
        assertEquals(AnalysisStatus.INVALID, result.analysisStatus());
        assertEquals(AnalysisDisposition.MANUAL_ANALYSIS_REQUIRED, result.analysisDisposition());
        assertEquals(AnalysisReviewReason.DOMAIN_VALIDATION_FAILED, result.analysisReviewReason());
    }

    @Test
    void routesModelRefusalToManualReview() {
        aiService.failWith(new ContentFilteredException("deterministic refusal"));
        AnalyzedIncident result = startPaymentIncident();
        assertPreservedCriticalTriage(result);
        assertNull(result.analysis());
        assertEquals(AnalysisStatus.UNAVAILABLE, result.analysisStatus());
        assertEquals(AnalysisDisposition.MANUAL_ANALYSIS_REQUIRED, result.analysisDisposition());
        assertEquals(AnalysisReviewReason.MODEL_REFUSED, result.analysisReviewReason());
    }

    @Test
    void routesProviderFailureToManualReview() {
        aiService.failWith(new RuntimeException("deterministic provider failure"));
        AnalyzedIncident result = startPaymentIncident();
        assertPreservedCriticalTriage(result);
        assertNull(result.analysis());
        assertEquals(AnalysisStatus.UNAVAILABLE, result.analysisStatus());
        assertEquals(AnalysisDisposition.MANUAL_ANALYSIS_REQUIRED, result.analysisDisposition());
        assertEquals(AnalysisReviewReason.PROVIDER_ERROR, result.analysisReviewReason());
    }

    private AnalyzedIncident startPaymentIncident() {
        Incident incident = new Incident(
                "INC-2001", "payments", "Payment authorization failed repeatedly.");
        return workflow.startInstance(incident)
                .await().atMost(Duration.ofSeconds(10))
                .as(AnalyzedIncident.class)
                .orElseThrow();
    }

    private IncidentAnalysis loadAnalysis(String fixture) throws IOException {
        Path path = Path.of("..", "scenarios", "ai-analysis", fixture);
        return objectMapper.readValue(path.toFile(), IncidentAnalysis.class);
    }

    private static void assertPreservedCriticalTriage(AnalyzedIncident result) {
        assertEquals("INC-2001", result.incidentId());
        assertEquals("payments", result.service());
        assertEquals("Payment authorization failed repeatedly.", result.summary());
        assertEquals(Severity.CRITICAL, result.severity());
        assertEquals(TriageRoute.IMMEDIATE_RESPONSE, result.triageRoute());
    }
}
