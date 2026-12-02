package dev.learnquarkus.flow;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import io.quarkus.test.junit.QuarkusTest;

@Tag("live-openai")
@QuarkusTest
@EnabledIfEnvironmentVariable(named = "LIVE_OPENAI_API_KEY", matches = ".+")
class LiveOpenAiModelSmokeTest {

    @Inject
    LiveIncidentAnalysisProbe probe;

    @Inject
    IncidentAnalysisValidator validator;

    @Test
    void obtainsValidatedStructuredOutputFromGpt6Luna() {
        assertDoesNotThrow(() -> validator.validate(probe.analyze()));
    }
}
