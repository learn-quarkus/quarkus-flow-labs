package dev.learnquarkus.flow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

class IncidentAnalysisValidatorTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final IncidentAnalysisValidator validator = new IncidentAnalysisValidator();

    @Test
    void acceptsThePreparedStructuredAnalysis() throws IOException {
        IncidentAnalysis analysis = load("accepted-payment-analysis.json");
        assertSame(analysis, validator.validate(analysis));
    }

    @Test
    void rejectsThePreparedInvalidRunbookIdentifier() throws IOException {
        InvalidIncidentAnalysisException failure = assertThrows(
                InvalidIncidentAnalysisException.class,
                () -> validator.validate(load("invalid-payment-analysis.json")));
        assertTrue(failure.getMessage().contains("lowercase kebab-case"));
    }

    @Test
    void rejectsMissingAndOutOfRangeDomainValues() {
        List<IncidentAnalysis> invalidValues = List.of(
                new IncidentAnalysis("", "Cause", 0.5, IncidentRisk.HIGH,
                        List.of("Evidence"), "payment-failures"),
                new IncidentAnalysis("Summary", "", 0.5, IncidentRisk.HIGH,
                        List.of("Evidence"), "payment-failures"),
                new IncidentAnalysis("Summary", "Cause", Double.NaN, IncidentRisk.HIGH,
                        List.of("Evidence"), "payment-failures"),
                new IncidentAnalysis("Summary", "Cause", 1.1, IncidentRisk.HIGH,
                        List.of("Evidence"), "payment-failures"),
                new IncidentAnalysis("Summary", "Cause", 0.5, null,
                        List.of("Evidence"), "payment-failures"),
                new IncidentAnalysis("Summary", "Cause", 0.5, IncidentRisk.HIGH,
                        List.of(), "payment-failures"),
                new IncidentAnalysis("Summary", "Cause", 0.5, IncidentRisk.HIGH,
                        List.of(" "), "payment-failures"));

        assertEquals(7, invalidValues.stream()
                .filter(analysis -> assertThrows(
                        InvalidIncidentAnalysisException.class,
                        () -> validator.validate(analysis)) != null)
                .count());
    }

    private IncidentAnalysis load(String fixture) throws IOException {
        Path path = Path.of("..", "scenarios", "ai-analysis", fixture);
        return objectMapper.readValue(path.toFile(), IncidentAnalysis.class);
    }
}
