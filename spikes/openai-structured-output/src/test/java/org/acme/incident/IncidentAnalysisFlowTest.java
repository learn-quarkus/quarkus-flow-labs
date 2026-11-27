package org.acme.incident;

import java.time.Duration;
import java.util.List;

import jakarta.inject.Inject;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
@QuarkusTest
class IncidentAnalysisFlowTest {

    @Inject
    IncidentAnalysisFlow flow;

    @Inject
    DeterministicIncidentAiService aiService;

    @BeforeEach
    void resetDeterministicAiService() {
        aiService.reset();
    }

    @Test
    void mapsDeterministicTypedAnalysisThroughTheWorkflow() {
        IncidentContext incident = sampleIncident();
        IncidentAnalysis expected = new IncidentAnalysis(
                "Checkout requests cannot acquire database connections.",
                "The connection pool is exhausted after deployment 2.4.1.",
                0.91,
                IncidentRisk.HIGH,
                List.of("No datasource connections are available", "Failures started after deployment 2.4.1"),
                "database-pool-exhaustion");
        aiService.respondWith(expected);

        IncidentAnalysis result = flow.startInstance(incident)
                .await().atMost(Duration.ofSeconds(10))
                .as(IncidentAnalysis.class)
                .orElseThrow();

        assertThat(result).isEqualTo(expected);
        assertThat(aiService.analyzedIncident()).isEqualTo(incident);
    }

    @Test
    void rejectsIncompleteModelOutputBeforeTheWorkflowCompletes() {
        IncidentContext incident = sampleIncident();
        aiService.respondWith(new IncidentAnalysis(
                "",
                "Connection pool exhaustion",
                1.2,
                null,
                List.of(),
                "restart service"));

        assertThatThrownBy(() -> flow.startInstance(incident)
                .await().atMost(Duration.ofSeconds(10)))
                .isInstanceOf(InvalidIncidentAnalysisException.class)
                .hasMessageContaining("summary is missing");
    }

    private static IncidentContext sampleIncident() {
        return new IncidentContext(
                "INC-1042",
                "Checkout requests timing out",
                "Timeout rate increased after release 2.4.1",
                List.of("HTTP 504 rate above 20%", "p95 latency above 8 seconds"),
                List.of(
                        "Connection acquisition timed out after 5000ms",
                        "Datasource default available connections: 0"));
    }

}
