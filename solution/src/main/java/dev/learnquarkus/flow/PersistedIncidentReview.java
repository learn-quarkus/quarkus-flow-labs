package dev.learnquarkus.flow;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "incident_review")
public class PersistedIncidentReview {

    @Id
    private String incidentId;

    @Enumerated(EnumType.STRING)
    private ApprovalStatus approvalStatus;

    private String reviewer;

    protected PersistedIncidentReview() {
    }

    PersistedIncidentReview(
            String incidentId,
            ApprovalStatus approvalStatus,
            String reviewer) {
        this.incidentId = incidentId;
        this.approvalStatus = approvalStatus;
        this.reviewer = reviewer;
    }

    public String incidentId() {
        return incidentId;
    }

    public ApprovalStatus approvalStatus() {
        return approvalStatus;
    }

    public String reviewer() {
        return reviewer;
    }

    void update(ApprovalStatus status, String reviewedBy) {
        approvalStatus = status;
        reviewer = reviewedBy;
    }
}
