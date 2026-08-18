package br.vcsaude.oncoia.core.assessment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import br.vcsaude.oncoia.core.shared.Ids;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "risk_assessment")
public class RiskAssessmentEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "patient_id", nullable = false)
    private UUID patientId;

    @Column(name = "cancer_type", nullable = false)
    private String cancerType = "BREAST";

    @Column(nullable = false)
    private String status;

    @Column(name = "model_key")
    private String modelKey;

    @Column(name = "model_version")
    private String modelVersion;

    @Column(name = "policy_version")
    private String policyVersion;

    private BigDecimal completeness;

    @Column(name = "abstention_reason")
    private String abstentionReason;

    @Column(name = "suggested_priority")
    private String suggestedPriority;

    @Column(name = "final_priority")
    private String finalPriority;

    @Column(nullable = false)
    private boolean synthetic = true;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @Column(name = "updated_by")
    private String updatedBy;

    @Version
    private Long version;

    @OneToOne(mappedBy = "assessment", cascade = CascadeType.ALL)
    private FeatureSnapshotEntity snapshot;

    @OneToOne(mappedBy = "assessment", cascade = CascadeType.ALL)
    private PredictionEntity prediction;

    @OneToMany(mappedBy = "assessment", cascade = CascadeType.ALL)
    private List<HumanReviewEntity> reviews = new ArrayList<>();

    public static RiskAssessmentEntity start(UUID org, UUID patientId, String actor) {
        RiskAssessmentEntity entity = new RiskAssessmentEntity();
        entity.id = Ids.v7();
        entity.organizationId = org;
        entity.patientId = patientId;
        entity.status = "REQUESTED";
        entity.modelKey = BreastDummyPredictor.MODEL_ID;
        entity.modelVersion = BreastDummyPredictor.MODEL_VERSION;
        entity.policyVersion = "1.0.0-demo";
        entity.createdBy = actor;
        entity.updatedBy = actor;
        return entity;
    }

    public void apply(BreastDummyPredictor.DummyResult result, String priority, FeatureSnapshotEntity snapshot,
            PredictionEntity prediction) {
        this.snapshot = snapshot;
        this.prediction = prediction;
        this.completeness = BigDecimal.valueOf(result.completeness());
        this.suggestedPriority = priority;
        if (result.abstained()) {
            this.status = "ABSTAINED";
            this.abstentionReason = result.abstentionReason();
        } else {
            this.status = "POLICY_APPLIED";
        }
        this.modelKey = result.modelId();
        this.modelVersion = result.modelVersion();
        this.updatedAt = Instant.now();
    }

    public void reviewed(String finalPriority, String actor) {
        this.finalPriority = finalPriority;
        this.status = "REVIEWED";
        this.updatedBy = actor;
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public String getCancerType() {
        return cancerType;
    }

    public String getStatus() {
        return status;
    }

    public String getModelKey() {
        return modelKey;
    }

    public String getModelVersion() {
        return modelVersion;
    }

    public String getPolicyVersion() {
        return policyVersion;
    }

    public BigDecimal getCompleteness() {
        return completeness;
    }

    public String getAbstentionReason() {
        return abstentionReason;
    }

    public String getSuggestedPriority() {
        return suggestedPriority;
    }

    public String getFinalPriority() {
        return finalPriority;
    }

    public boolean isSynthetic() {
        return synthetic;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public FeatureSnapshotEntity getSnapshot() {
        return snapshot;
    }

    public PredictionEntity getPrediction() {
        return prediction;
    }

    public List<HumanReviewEntity> getReviews() {
        return reviews;
    }
}

@Entity
@Table(name = "feature_snapshot")
class FeatureSnapshotEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @OneToOne
    @JoinColumn(name = "assessment_id", nullable = false)
    private RiskAssessmentEntity assessment;

    @Column(name = "schema_version", nullable = false)
    private String schemaVersion;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private Map<String, Object> payload;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "critical_fields_missing", nullable = false)
    private List<String> criticalFieldsMissing;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    static FeatureSnapshotEntity of(RiskAssessmentEntity assessment, Map<String, Object> payload, List<String> missing) {
        FeatureSnapshotEntity entity = new FeatureSnapshotEntity();
        entity.id = Ids.v7();
        entity.organizationId = assessment.getOrganizationId();
        entity.assessment = assessment;
        entity.schemaVersion = BreastDummyPredictor.FEATURE_SCHEMA;
        entity.payload = payload;
        entity.criticalFieldsMissing = missing;
        return entity;
    }

    List<String> getCriticalFieldsMissing() {
        return criticalFieldsMissing;
    }

    Map<String, Object> getPayload() {
        return payload;
    }
}

@Entity
@Table(name = "prediction")
class PredictionEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @OneToOne
    @JoinColumn(name = "assessment_id", nullable = false)
    private RiskAssessmentEntity assessment;

    private BigDecimal score;

    @Column(name = "delay_risk_score")
    private BigDecimal delayRiskScore;

    @Column(name = "risk_band")
    private String riskBand;

    private BigDecimal confidence;

    @Column(name = "uncertainty_lower")
    private BigDecimal uncertaintyLower;

    @Column(name = "uncertainty_upper")
    private BigDecimal uncertaintyUpper;

    @Column(name = "out_of_distribution", nullable = false)
    private boolean outOfDistribution;

    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt = Instant.now();

    @OneToMany(mappedBy = "prediction", cascade = CascadeType.ALL)
    private List<PredictionFactorEntity> factors = new ArrayList<>();

    static PredictionEntity of(RiskAssessmentEntity assessment, BreastDummyPredictor.DummyResult result) {
        PredictionEntity entity = new PredictionEntity();
        entity.id = Ids.v7();
        entity.organizationId = assessment.getOrganizationId();
        entity.assessment = assessment;
        entity.score = result.score() == null ? null : BigDecimal.valueOf(result.score());
        entity.delayRiskScore = result.delayRiskScore() == null ? null : BigDecimal.valueOf(result.delayRiskScore());
        entity.riskBand = result.riskBand();
        entity.confidence = result.confidence() == null ? null : BigDecimal.valueOf(result.confidence());
        entity.uncertaintyLower = result.uncertaintyLower() == null ? null : BigDecimal.valueOf(result.uncertaintyLower());
        entity.uncertaintyUpper = result.uncertaintyUpper() == null ? null : BigDecimal.valueOf(result.uncertaintyUpper());
        entity.outOfDistribution = result.outOfDistribution();
        if (result.factors() != null) {
            for (Map<String, Object> factor : result.factors()) {
                entity.factors.add(PredictionFactorEntity.of(entity, factor));
            }
        }
        return entity;
    }

    BigDecimal getScore() {
        return score;
    }

    BigDecimal getDelayRiskScore() {
        return delayRiskScore;
    }

    String getRiskBand() {
        return riskBand;
    }

    BigDecimal getConfidence() {
        return confidence;
    }

    BigDecimal getUncertaintyLower() {
        return uncertaintyLower;
    }

    BigDecimal getUncertaintyUpper() {
        return uncertaintyUpper;
    }

    boolean isOutOfDistribution() {
        return outOfDistribution;
    }

    List<PredictionFactorEntity> getFactors() {
        return factors;
    }
}

@Entity
@Table(name = "prediction_factor")
class PredictionFactorEntity {

    @Id
    private UUID id;

    @jakarta.persistence.ManyToOne
    @JoinColumn(name = "prediction_id", nullable = false)
    private PredictionEntity prediction;

    private String name;
    private String direction;
    private BigDecimal importance;

    @Column(name = "display_value")
    private String displayValue;

    static PredictionFactorEntity of(PredictionEntity prediction, Map<String, Object> factor) {
        PredictionFactorEntity entity = new PredictionFactorEntity();
        entity.id = Ids.v7();
        entity.prediction = prediction;
        entity.name = String.valueOf(factor.get("name"));
        entity.direction = String.valueOf(factor.get("direction"));
        entity.importance = BigDecimal.valueOf(((Number) factor.get("importance")).doubleValue());
        entity.displayValue = String.valueOf(factor.get("displayValue"));
        return entity;
    }

    String getName() {
        return name;
    }

    String getDirection() {
        return direction;
    }

    BigDecimal getImportance() {
        return importance;
    }

    String getDisplayValue() {
        return displayValue;
    }
}

@Entity
@Table(name = "human_review")
class HumanReviewEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @jakarta.persistence.ManyToOne
    @JoinColumn(name = "assessment_id", nullable = false)
    private RiskAssessmentEntity assessment;

    private String decision;
    private String justification;

    @Column(name = "final_priority")
    private String finalPriority;

    private String reviewer;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    static HumanReviewEntity of(RiskAssessmentEntity assessment, String decision, String justification, String priority,
            String reviewer) {
        HumanReviewEntity entity = new HumanReviewEntity();
        entity.id = Ids.v7();
        entity.organizationId = assessment.getOrganizationId();
        entity.assessment = assessment;
        entity.decision = decision;
        entity.justification = justification;
        entity.finalPriority = priority;
        entity.reviewer = reviewer;
        return entity;
    }

    String getDecision() {
        return decision;
    }

    String getJustification() {
        return justification;
    }

    String getFinalPriority() {
        return finalPriority;
    }

    String getReviewer() {
        return reviewer;
    }

    Instant getCreatedAt() {
        return createdAt;
    }
}
