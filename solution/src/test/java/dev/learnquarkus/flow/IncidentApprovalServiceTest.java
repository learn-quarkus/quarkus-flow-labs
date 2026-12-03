package dev.learnquarkus.flow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

class IncidentApprovalServiceTest {

    private final IncidentApprovalService service = new IncidentApprovalService();

    @Test
    void validatesMatchingDecisionAndPreservesAnalyzedIncident() {
        AnalyzedIncident incident = acceptedIncident();
        ApprovalRequest request = service.prepareRequest("flow-123", incident);
        ApprovalDecision decision = new ApprovalDecision("INC-2001", true, "alice");

        assertEquals("flow-123", request.flowInstanceId());
        ApprovalReview review = service.validateDecision(request, decision);

        assertSame(incident, review.incident());
        assertSame(decision, review.decision());
        ReviewedIncident result = service.approved(review);
        assertSame(incident, result.incident());
        assertEquals(ApprovalStatus.APPROVED, result.approvalStatus());
        assertEquals("alice", result.reviewer());
    }

    @Test
    void rejectsDecisionForAnotherIncident() {
        InvalidApprovalDecisionException failure = assertThrows(
                InvalidApprovalDecisionException.class,
                () -> service.validateDecision(
                        service.prepareRequest("flow-123", acceptedIncident()),
                        new ApprovalDecision("INC-OTHER", true, "alice")));

        assertEquals(
                "Approval incidentId does not match the waiting incident",
                failure.getMessage());
    }

    @Test
    void rejectsBlankReviewer() {
        InvalidApprovalDecisionException failure = assertThrows(
                InvalidApprovalDecisionException.class,
                () -> service.validateDecision(
                        service.prepareRequest("flow-123", acceptedIncident()),
                        new ApprovalDecision("INC-2001", false, " ")));

        assertEquals("Approval reviewer is required", failure.getMessage());
    }

    @Test
    void rejectsIncidentWithoutAcceptedAnalysis() {
        AnalyzedIncident incident = new AnalyzedIncident(
                "INC-2001",
                "payments",
                "Payment authorization failed repeatedly.",
                Severity.CRITICAL,
                TriageRoute.IMMEDIATE_RESPONSE,
                null,
                AnalysisStatus.INVALID,
                AnalysisDisposition.MANUAL_ANALYSIS_REQUIRED,
                AnalysisReviewReason.DOMAIN_VALIDATION_FAILED);

        assertThrows(
                InvalidApprovalDecisionException.class,
                () -> service.prepareRequest("flow-123", incident));
    }

    private static AnalyzedIncident acceptedIncident() {
        IncidentAnalysis analysis = new IncidentAnalysis(
                "Payment authorization failures correlate with dependency errors.",
                "The payment gateway dependency is likely degraded.",
                0.86,
                IncidentRisk.HIGH,
                List.of("Repeated authorization failures were observed."),
                "inspect-payment-gateway");
        return new AnalyzedIncident(
                "INC-2001",
                "payments",
                "Payment authorization failed repeatedly.",
                Severity.CRITICAL,
                TriageRoute.IMMEDIATE_RESPONSE,
                analysis,
                AnalysisStatus.ACCEPTED,
                AnalysisDisposition.ANALYSIS_READY,
                null);
    }
}
