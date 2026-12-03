package dev.learnquarkus.flow;

import jakarta.enterprise.context.ApplicationScoped;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import io.quarkiverse.langchain4j.RegisterAiService;

@ApplicationScoped
@RegisterAiService
@SystemMessage("""
        You are a cautious incident analyst. Analyze only the supplied fictional incident.
        Do not invent evidence. Return a hypothesis, never a confirmed diagnosis.
        Populate every response field. analysisSummary and probableCause must be non-blank.
        Evidence must contain at least one non-blank observation from the incident.
        Recommend a lowercase kebab-case runbook identifier, never a command or URL.
        Confidence is from 0.0 through 1.0. Risk is LOW, MEDIUM, HIGH, or CRITICAL.
        Do not change the deterministic severity or triage route.
        """)
public interface IncidentAiService {

    @UserMessage("""
            Analyze this incident and return the required structured response:
            {{incident}}
            """)
    IncidentAnalysis analyze(@V("incident") TriagedIncident incident);
}
