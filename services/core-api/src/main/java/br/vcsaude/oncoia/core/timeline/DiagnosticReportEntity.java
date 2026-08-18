package br.vcsaude.oncoia.core.timeline;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import br.vcsaude.oncoia.core.shared.Ids;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "diagnostic_report")
public class DiagnosticReportEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "patient_id", nullable = false)
    private UUID patientId;

    @Column(nullable = false)
    private String modality;

    private Integer birads;

    private String summary;

    @Column(name = "observed_on", nullable = false)
    private LocalDate observedOn;

    @Column(name = "source_system", nullable = false)
    private String sourceSystem = "UI";

    @Column(nullable = false)
    private boolean synthetic = true;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "created_by")
    private String createdBy;

    public static DiagnosticReportEntity create(UUID org, UUID patientId, String modality, Integer birads, String summary,
            LocalDate observedOn, String actor) {
        DiagnosticReportEntity entity = new DiagnosticReportEntity();
        entity.id = Ids.v7();
        entity.organizationId = org;
        entity.patientId = patientId;
        entity.modality = modality;
        entity.birads = birads;
        entity.summary = summary;
        entity.observedOn = observedOn;
        entity.createdBy = actor;
        return entity;
    }

    public UUID getId() {
        return id;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public String getModality() {
        return modality;
    }

    public Integer getBirads() {
        return birads;
    }

    public String getSummary() {
        return summary;
    }

    public LocalDate getObservedOn() {
        return observedOn;
    }
}
