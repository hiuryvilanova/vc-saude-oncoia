package br.vcsaude.oncoia.core.interop;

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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "import_job")
public class ImportJobEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private String format;

    @Column(nullable = false)
    private String status;

    @Column(name = "accepted_count", nullable = false)
    private int acceptedCount;

    @Column(name = "rejected_count", nullable = false)
    private int rejectedCount;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private Map<String, Object> report = Map.of();

    @Column(name = "source_system", nullable = false)
    private String sourceSystem;

    @Column(nullable = false)
    private boolean synthetic = true;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "created_by")
    private String createdBy;

    @OneToMany(mappedBy = "importJob", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DataQualityIssueEntity> issues = new ArrayList<>();

    public static ImportJobEntity start(UUID organizationId, String format, String sourceSystem, String actor) {
        ImportJobEntity entity = new ImportJobEntity();
        entity.id = Ids.v7();
        entity.organizationId = organizationId;
        entity.format = format;
        entity.status = "RUNNING";
        entity.sourceSystem = sourceSystem;
        entity.createdBy = actor;
        return entity;
    }

    public void complete(int accepted, int rejected, Map<String, Object> report) {
        this.acceptedCount = accepted;
        this.rejectedCount = rejected;
        this.report = report;
        this.status = rejected > 0 && accepted == 0 ? "REJECTED" : "COMPLETED";
    }

    public void addIssue(String code, String message, String excerpt) {
        issues.add(DataQualityIssueEntity.of(this, code, message, excerpt));
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public String getFormat() {
        return format;
    }

    public String getStatus() {
        return status;
    }

    public int getAcceptedCount() {
        return acceptedCount;
    }

    public int getRejectedCount() {
        return rejectedCount;
    }

    public Map<String, Object> getReport() {
        return report;
    }

    public String getSourceSystem() {
        return sourceSystem;
    }

    public boolean isSynthetic() {
        return synthetic;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<DataQualityIssueEntity> getIssues() {
        return issues;
    }
}

@Entity
@Table(name = "data_quality_issue")
class DataQualityIssueEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @ManyToOne
    @JoinColumn(name = "import_job_id")
    private ImportJobEntity importJob;

    @Column(nullable = false)
    private String code;

    @Column(nullable = false)
    private String message;

    @Column(name = "raw_excerpt")
    private String rawExcerpt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    static DataQualityIssueEntity of(ImportJobEntity job, String code, String message, String excerpt) {
        DataQualityIssueEntity entity = new DataQualityIssueEntity();
        entity.id = Ids.v7();
        entity.organizationId = job.getOrganizationId();
        entity.importJob = job;
        entity.code = code;
        entity.message = message;
        entity.rawExcerpt = excerpt == null ? null : excerpt.substring(0, Math.min(excerpt.length(), 500));
        return entity;
    }

    String getCode() {
        return code;
    }

    String getMessage() {
        return message;
    }

    String getRawExcerpt() {
        return rawExcerpt;
    }
}
