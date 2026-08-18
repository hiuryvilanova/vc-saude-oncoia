package br.vcsaude.oncoia.core.research;

import java.math.BigDecimal;
import java.util.UUID;

import br.vcsaude.oncoia.core.shared.Ids;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "research_silent_prediction")
public class ResearchSilentPredictionEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "run_id", nullable = false)
    private UUID runId;

    @Column(name = "patient_id", nullable = false)
    private UUID patientId;

    @Column(nullable = false)
    private boolean abstained;

    @Column(name = "risk_band")
    private String riskBand;

    private BigDecimal score;

    @Column(name = "abstention_reason")
    private String abstentionReason;

    public static ResearchSilentPredictionEntity of(
            UUID organizationId,
            UUID runId,
            UUID patientId,
            boolean abstained,
            String riskBand,
            Double score,
            String abstentionReason) {
        ResearchSilentPredictionEntity entity = new ResearchSilentPredictionEntity();
        entity.id = Ids.v7();
        entity.organizationId = organizationId;
        entity.runId = runId;
        entity.patientId = patientId;
        entity.abstained = abstained;
        entity.riskBand = riskBand;
        entity.score = score == null ? null : BigDecimal.valueOf(score);
        entity.abstentionReason = abstentionReason;
        return entity;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public boolean isAbstained() {
        return abstained;
    }

    public String getRiskBand() {
        return riskBand;
    }

    public BigDecimal getScore() {
        return score;
    }

    public String getAbstentionReason() {
        return abstentionReason;
    }
}
