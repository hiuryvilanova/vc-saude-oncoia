package br.vcsaude.oncoia.core.research;

import java.time.Instant;
import java.util.UUID;

import br.vcsaude.oncoia.core.shared.Ids;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "research_silent_run")
public class ResearchSilentRunEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "cohort_id", nullable = false)
    private UUID cohortId;

    @Column(name = "model_key", nullable = false)
    private String modelKey;

    @Column(name = "model_version", nullable = false)
    private String modelVersion;

    @Column(nullable = false)
    private String status;

    @Column(name = "visible_to_care", nullable = false)
    private boolean visibleToCare;

    @Column(name = "prediction_count", nullable = false)
    private int predictionCount;

    @Column(name = "abstained_count", nullable = false)
    private int abstainedCount;

    @Column(name = "interruption_reason")
    private String interruptionReason;

    @Column(nullable = false)
    private boolean synthetic = true;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "created_by")
    private String createdBy;

    public static ResearchSilentRunEntity start(
            UUID organizationId, UUID cohortId, String modelKey, String modelVersion, String actor) {
        ResearchSilentRunEntity entity = new ResearchSilentRunEntity();
        entity.id = Ids.v7();
        entity.organizationId = organizationId;
        entity.cohortId = cohortId;
        entity.modelKey = modelKey;
        entity.modelVersion = modelVersion;
        entity.status = "RUNNING";
        entity.visibleToCare = false;
        entity.createdBy = actor;
        return entity;
    }

    public void record(int predictions, int abstained, String resolvedModelVersion) {
        this.predictionCount = predictions;
        this.abstainedCount = abstained;
        if (resolvedModelVersion != null && !resolvedModelVersion.isBlank()) {
            this.modelVersion = resolvedModelVersion;
        }
        if (ResearchRules.shouldInterrupt(abstained, predictions)) {
            this.status = "INTERRUPTED";
            this.interruptionReason = "ABSTENTION_RATE_ABOVE_THRESHOLD";
        } else {
            this.status = "COMPLETED";
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getCohortId() {
        return cohortId;
    }

    public String getModelKey() {
        return modelKey;
    }

    public String getModelVersion() {
        return modelVersion;
    }

    public String getStatus() {
        return status;
    }

    public boolean isVisibleToCare() {
        return visibleToCare;
    }

    public int getPredictionCount() {
        return predictionCount;
    }

    public int getAbstainedCount() {
        return abstainedCount;
    }

    public String getInterruptionReason() {
        return interruptionReason;
    }

    public boolean isSynthetic() {
        return synthetic;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
