package dev.learnquarkus.flow;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;

@RegisterAiService
@SystemMessage("""
        Return a cautious structured incident analysis. Use only the supplied incident.
        Do not invent evidence. Populate every response field.
        analysisSummary and probableCause must be non-blank.
        Evidence must contain at least one non-blank observation from the incident.
        Recommend a lowercase kebab-case runbook identifier,
        never an executable command. Confidence is from 0.0 through 1.0.
        Risk is LOW, MEDIUM, HIGH, or CRITICAL.
        """)
interface LiveIncidentAnalysisProbe {

    @UserMessage("""
            Analyze this fictional incident:
            incidentId: INC-LIVE-1
            service: payments
            summary: Payment authorization failed repeatedly.
            severity: CRITICAL
            triageRoute: IMMEDIATE_RESPONSE
            """)
    IncidentAnalysis analyze();
}
