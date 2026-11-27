package org.acme.incident;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.Instant;

@Entity
public class DecisionRecord {

    @Id
    public String incidentId;
    public String status;
    public String reviewer;
    public Instant recordedAt;

    protected DecisionRecord() {
    }

    DecisionRecord(String incidentId, String status, String reviewer) {
        this.incidentId = incidentId;
        this.status = status;
        this.reviewer = reviewer;
        this.recordedAt = Instant.now();
    }
}
