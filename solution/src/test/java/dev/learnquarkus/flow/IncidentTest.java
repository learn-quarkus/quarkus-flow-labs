package dev.learnquarkus.flow;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.function.Function;

import org.junit.jupiter.api.Test;

class IncidentTest {

    @Test
    void normalizesRequiredFields() {
        Incident incident = new Incident(
                "  INC-1001  ",
                "  checkout  ",
                "  Checkout requests are responding more slowly than expected.  ");

        assertAll(
                () -> assertEquals("INC-1001", incident.incidentId()),
                () -> assertEquals("checkout", incident.service()),
                () -> assertEquals(
                        "Checkout requests are responding more slowly than expected.",
                        incident.summary()));
    }

    @Test
    void rejectsBlankIncidentIds() {
        assertRequired("incidentId", value -> new Incident(value, "checkout", "summary"));
    }

    @Test
    void rejectsBlankServices() {
        assertRequired("service", value -> new Incident("INC-1001", value, "summary"));
    }

    @Test
    void rejectsBlankSummaries() {
        assertRequired("summary", value -> new Incident("INC-1001", "checkout", value));
    }

    private static void assertRequired(String field, Function<String, Incident> factory) {
        for (String invalid : new String[] { null, "", "  \t\n" }) {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> factory.apply(invalid));

            assertEquals(field + " must not be blank", exception.getMessage());
        }
    }
}
