package dev.learnquarkus.flow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DeterministicIncidentAiServiceTest {

    private final DeterministicIncidentAiService aiService = new DeterministicIncidentAiService();

    @BeforeEach
    void reset() {
        aiService.reset();
    }

    @Test
    void returnsAConfiguredAnalysisWithoutCallingAProvider() {
        TriagedIncident incident = incident();
        IncidentAnalysis analysis = analysis();
        aiService.respondWith(analysis);
        assertSame(analysis, aiService.analyze(incident));
        assertEquals(incident, aiService.analyzedIncident());
    }

    @Test
    void representsAnUnavailableProviderWithoutNetworkAccess() {
        TriagedIncident incident = incident();
        RuntimeException unavailable = new RuntimeException("deterministic provider failure");
        aiService.failWith(unavailable);
        assertSame(unavailable, assertThrows(RuntimeException.class, () -> aiService.analyze(incident)));
        assertEquals(incident, aiService.analyzedIncident());
    }

    private static TriagedIncident incident() {
        return new TriagedIncident(
                "INC-2001", "payments", "Payment authorization failed repeatedly.",
                Severity.CRITICAL, TriageRoute.IMMEDIATE_RESPONSE);
    }

    private static IncidentAnalysis analysis() {
        return new IncidentAnalysis(
                "Repeated payment authorization attempts are failing.",
                "The payment gateway may be rejecting authorization requests.",
                0.82,
                IncidentRisk.HIGH,
                List.of("Payment authorization failed repeatedly."),
                "payment-authorization-failures");
    }
}
