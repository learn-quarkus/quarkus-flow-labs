package org.acme.incident;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import java.util.Optional;

@ApplicationScoped
public class DecisionStore {

    private final EntityManager entityManager;

    DecisionStore(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional
    public ApprovalResult record(ApprovalDecision decision) {
        String status = decision.approved() ? "APPROVED" : "REJECTED";
        entityManager.persist(new DecisionRecord(
                decision.incidentId(), status, decision.reviewer()));
        return new ApprovalResult(decision.incidentId(), status, decision.reviewer());
    }

    public Optional<ApprovalResult> find(String incidentId) {
        return Optional.ofNullable(entityManager.find(DecisionRecord.class, incidentId))
                .map(record -> new ApprovalResult(
                        record.incidentId, record.status, record.reviewer));
    }
}
