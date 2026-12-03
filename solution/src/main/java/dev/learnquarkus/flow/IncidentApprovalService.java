package dev.learnquarkus.flow;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class IncidentApprovalService {

    public ApprovalRequest prepareRequest(
            String flowInstanceId,
            AnalyzedIncident incident) {
        if (isBlank(flowInstanceId)) {
            throw new InvalidApprovalDecisionException(
                    "Flow instance ID is required for approval correlation");
        }
        if (incident == null
                || incident.analysisStatus() != AnalysisStatus.ACCEPTED
                || incident.analysisDisposition() != AnalysisDisposition.ANALYSIS_READY) {
            throw new InvalidApprovalDecisionException(
                    "Approval requires an incident with accepted analysis");
        }
        return new ApprovalRequest(flowInstanceId, incident);
    }

    public ApprovalReview validateDecision(
            ApprovalRequest request,
            ApprovalDecision decision) {
        AnalyzedIncident incident = request == null ? null : request.incident();
        if (incident == null
                || incident.analysisStatus() != AnalysisStatus.ACCEPTED
                || incident.analysisDisposition() != AnalysisDisposition.ANALYSIS_READY) {
            throw new InvalidApprovalDecisionException(
                    "Approval requires an incident with accepted analysis");
        }
        if (decision == null || isBlank(decision.incidentId())) {
            throw new InvalidApprovalDecisionException("Approval incidentId is required");
        }
        if (!incident.incidentId().equals(decision.incidentId())) {
            throw new InvalidApprovalDecisionException(
                    "Approval incidentId does not match the waiting incident");
        }
        if (isBlank(decision.reviewer())) {
            throw new InvalidApprovalDecisionException("Approval reviewer is required");
        }
        return new ApprovalReview(incident, decision);
    }

    public ReviewedIncident approved(ApprovalReview review) {
        return complete(review, ApprovalStatus.APPROVED);
    }

    public ReviewedIncident rejected(ApprovalReview review) {
        return complete(review, ApprovalStatus.REJECTED);
    }

    private static ReviewedIncident complete(
            ApprovalReview review,
            ApprovalStatus status) {
        return new ReviewedIncident(
                review.incident(),
                status,
                review.decision().reviewer());
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
