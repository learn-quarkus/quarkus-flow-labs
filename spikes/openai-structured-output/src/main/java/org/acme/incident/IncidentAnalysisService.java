package org.acme.incident;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class IncidentAnalysisService {

    private final IncidentAiService aiService;
    private final IncidentAnalysisValidator validator;

    public IncidentAnalysisService(IncidentAiService aiService, IncidentAnalysisValidator validator) {
        this.aiService = aiService;
        this.validator = validator;
    }

    public IncidentAnalysis analyze(IncidentContext incident) {
        return validator.validate(aiService.analyze(incident));
    }
}
