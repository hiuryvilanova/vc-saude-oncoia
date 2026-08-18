package br.vcsaude.oncoia.core.queue;

import java.time.Instant;
import java.util.UUID;

import br.vcsaude.oncoia.core.shared.Ids;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "queue_entry")
public class QueueEntryEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "queue_id", nullable = false)
    private UUID queueId;

    @Column(name = "assessment_id", nullable = false)
    private UUID assessmentId;

    @Column(name = "patient_id", nullable = false)
    private UUID patientId;

    @Column(name = "suggested_priority", nullable = false)
    private String suggestedPriority;

    @Column(name = "final_priority", nullable = false)
    private String finalPriority;

    @Column(nullable = false)
    private String status = "OPEN";

    @Column(name = "entered_at", nullable = false)
    private Instant enteredAt = Instant.now();

    private String justification;

    public static QueueEntryEntity enter(UUID org, UUID queueId, UUID assessmentId, UUID patientId, String suggested,
            String finalPriority, String justification) {
        QueueEntryEntity entity = new QueueEntryEntity();
        entity.id = Ids.v7();
        entity.organizationId = org;
        entity.queueId = queueId;
        entity.assessmentId = assessmentId;
        entity.patientId = patientId;
        entity.suggestedPriority = suggested;
        entity.finalPriority = finalPriority;
        entity.justification = justification;
        return entity;
    }

    public UUID getId() {
        return id;
    }

    public UUID getQueueId() {
        return queueId;
    }

    public UUID getAssessmentId() {
        return assessmentId;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public String getSuggestedPriority() {
        return suggestedPriority;
    }

    public String getFinalPriority() {
        return finalPriority;
    }

    public String getStatus() {
        return status;
    }

    public Instant getEnteredAt() {
        return enteredAt;
    }

    public String getJustification() {
        return justification;
    }
}
