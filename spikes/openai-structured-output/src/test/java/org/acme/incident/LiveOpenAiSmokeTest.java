package org.acme.incident;

import java.time.Duration;
import java.util.List;

import jakarta.inject.Inject;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("live-openai")
@QuarkusTest
@EnabledIfEnvironmentVariable(named = "LIVE_OPENAI_API_KEY", matches = ".+")
class LiveOpenAiSmokeTest {

    @Inject
    IncidentAnalysisFlow flow;

    @Test
    void obtainsValidatedStructuredOutputFromOpenAi() {
        IncidentContext incident = new IncidentContext(
                "INC-LIVE-1",
                "Checkout requests timing out",
                "Timeout rate increased after release 2.4.1",
                List.of("HTTP 504 rate above 20%", "p95 latency above 8 seconds"),
                List.of(
                        "Connection acquisition timed out after 5000ms",
                        "Datasource default available connections: 0"));

        IncidentAnalysis analysis = flow.startInstance(incident)
                .await().atMost(Duration.ofSeconds(60))
                .as(IncidentAnalysis.class)
                .orElseThrow();

        assertThat(analysis.summary()).isNotBlank();
        assertThat(analysis.probableCause()).isNotBlank();
        assertThat(analysis.confidence()).isBetween(0.0, 1.0);
        assertThat(analysis.risk()).isNotNull();
        assertThat(analysis.evidence()).isNotEmpty();
        assertThat(analysis.recommendedRunbook()).matches("[a-z0-9]+(?:-[a-z0-9]+)*");
    }
}
