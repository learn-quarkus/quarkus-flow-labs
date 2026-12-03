package dev.learnquarkus.flow;

import jakarta.enterprise.context.ApplicationScoped;

import dev.langchain4j.exception.ContentFilteredException;

@ApplicationScoped
public class IncidentAnalysisService {

    private final IncidentAiService aiService;
    private final IncidentAnalysisValidator validator;

    public IncidentAnalysisService(
            IncidentAiService aiService,
            IncidentAnalysisValidator validator) {
        this.aiService = aiService;
        this.validator = validator;
    }

    public AnalysisRequest requestAnalysis(TriagedIncident incident) {
        try {
            return new AnalysisRequest(incident, aiService.analyze(incident), null);
        } catch (ContentFilteredException refused) {
            return new AnalysisRequest(incident, null, AnalysisReviewReason.MODEL_REFUSED);
        } catch (RuntimeException providerFailure) {
            return new AnalysisRequest(incident, null, AnalysisReviewReason.PROVIDER_ERROR);
        }
    }

    public AnalysisOutcome validateAnalysis(AnalysisRequest request) {
        if (request.failureReason() != null) {
            return new AnalysisOutcome(
                    request.incident(),
                    null,
                    AnalysisStatus.UNAVAILABLE,
                    request.failureReason());
        }
        try {
            return new AnalysisOutcome(
                    request.incident(),
                    validator.validate(request.analysis()),
                    AnalysisStatus.ACCEPTED,
                    null);
        } catch (InvalidIncidentAnalysisException invalid) {
            return new AnalysisOutcome(
                    request.incident(),
                    null,
                    AnalysisStatus.INVALID,
                    AnalysisReviewReason.DOMAIN_VALIDATION_FAILED);
        }
    }

    public AnalyzedIncident analysisReady(AnalysisOutcome outcome) {
        return complete(outcome, AnalysisDisposition.ANALYSIS_READY);
    }

    public AnalyzedIncident manualAnalysisRequired(AnalysisOutcome outcome) {
        return complete(outcome, AnalysisDisposition.MANUAL_ANALYSIS_REQUIRED);
    }

    private static AnalyzedIncident complete(
            AnalysisOutcome outcome,
            AnalysisDisposition disposition) {
        TriagedIncident incident = outcome.incident();
        return new AnalyzedIncident(
                incident.incidentId(),
                incident.service(),
                incident.summary(),
                incident.severity(),
                incident.triageRoute(),
                outcome.analysis(),
                outcome.analysisStatus(),
                disposition,
                outcome.analysisReviewReason());
    }
}
