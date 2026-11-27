package org.acme.incident;

import java.util.List;

public record IncidentContext(
        String incidentId,
        String title,
        String description,
        List<String> symptoms,
        List<String> logExcerpt) {
}
