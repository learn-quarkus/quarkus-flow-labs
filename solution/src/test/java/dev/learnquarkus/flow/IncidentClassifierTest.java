package dev.learnquarkus.flow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class IncidentClassifierTest {

    private final IncidentClassifier classifier = new IncidentClassifier();

    @Test
    void classifiesCriticalSymptomsCaseInsensitively() {
        assertSeverity("Checkout is UNAVAILABLE.", Severity.CRITICAL);
        assertSeverity("Payment failure rate increased.", Severity.CRITICAL);
        assertSeverity("Payment authorization failed repeatedly.", Severity.CRITICAL);
    }

    @Test
    void classifiesHighSymptomsCaseInsensitively() {
        assertSeverity("Checkout is responding SLOWLY.", Severity.HIGH);
        assertSeverity("Inventory latency increased.", Severity.HIGH);
    }

    @Test
    void routesUnknownSymptomsToTheMediumFallback() {
        assertSeverity("Inventory count differs from the expected quantity.", Severity.MEDIUM);
    }

    @Test
    void givesCriticalSymptomsPrecedence() {
        assertSeverity("Checkout is slow because payment authorization failed.", Severity.CRITICAL);
    }

    private void assertSeverity(String summary, Severity expected) {
        Incident incident = new Incident("INC-TEST", "test-service", summary);

        assertEquals(expected, classifier.classify(incident).severity());
    }
}
