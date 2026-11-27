package org.acme.incident;

import jakarta.enterprise.context.ApplicationScoped;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import io.quarkiverse.langchain4j.RegisterAiService;

@ApplicationScoped
@RegisterAiService
@SystemMessage("""
        You are a cautious incident analyst. Analyze only the supplied sanitized context.
        Do not invent evidence. Recommend a runbook identifier, never an executable command.
        The recommendedRunbook value must match lowercase kebab case, for example database-pool-exhaustion.
        Confidence is a number from 0.0 through 1.0. Risk is LOW, MEDIUM, HIGH, or CRITICAL.
        """)
public interface IncidentAiService {

    @UserMessage("""
            Analyze this incident and return the required structured response:
            {{incident}}
            """)
    IncidentAnalysis analyze(@V("incident") IncidentContext incident);
}
