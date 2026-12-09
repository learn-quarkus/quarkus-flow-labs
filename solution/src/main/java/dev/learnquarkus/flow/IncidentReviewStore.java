package dev.learnquarkus.flow;

import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class IncidentReviewStore {

    private final EntityManager entityManager;

    public IncidentReviewStore(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional
    public ReviewedIncident record(ReviewedIncident reviewedIncident) {
        String incidentId = reviewedIncident.incident().incidentId();
        PersistedIncidentReview review = entityManager.find(
                PersistedIncidentReview.class, incidentId);
        if (review == null) {
            entityManager.persist(new PersistedIncidentReview(
                    incidentId,
                    reviewedIncident.approvalStatus(),
                    reviewedIncident.reviewer()));
        } else {
            review.update(
                    reviewedIncident.approvalStatus(),
                    reviewedIncident.reviewer());
        }
        return reviewedIncident;
    }

    @Transactional
    public Optional<IncidentReviewResult> find(String incidentId) {
        PersistedIncidentReview review = entityManager.find(
                PersistedIncidentReview.class, incidentId);
        if (review == null) {
            return Optional.empty();
        }
        return Optional.of(new IncidentReviewResult(
                review.incidentId(),
                review.approvalStatus(),
                review.reviewer()));
    }
}
