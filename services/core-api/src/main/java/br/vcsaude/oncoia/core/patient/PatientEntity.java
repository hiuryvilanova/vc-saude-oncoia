package br.vcsaude.oncoia.core.patient;

import java.time.Instant;
import java.util.UUID;

import br.vcsaude.oncoia.core.shared.Ids;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "patient")
public class PatientEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "facility_id")
    private UUID facilityId;

    @Column(nullable = false)
    private String pseudonym;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    @Column(name = "birth_year")
    private Integer birthYear;

    private String sex;

    @Column(nullable = false)
    private String status = "ACTIVE";

    @Column(name = "source_system", nullable = false)
    private String sourceSystem = "UI";

    @Column(name = "provenance_id")
    private UUID provenanceId;

    @Column(nullable = false)
    private boolean synthetic = true;

    @Column(name = "generator_source", nullable = false)
    private String generatorSource = "VC_SAUDE_ONCOIA_SYNTHETIC_GENERATOR";

    @Column(name = "generator_version", nullable = false)
    private String generatorVersion = "1.0.0";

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

    public static PatientEntity create(UUID organizationId, UUID facilityId, String displayName, Integer birthYear,
            String sex, String actor) {
        PatientEntity entity = new PatientEntity();
        entity.id = Ids.v7();
        entity.organizationId = organizationId;
        entity.facilityId = facilityId;
        String hex = entity.id.toString().replace("-", "");
        entity.pseudonym = "SYN-" + hex.substring(hex.length() - 8).toUpperCase();
        entity.displayName = displayName;
        entity.birthYear = birthYear;
        entity.sex = sex;
        entity.createdBy = actor;
        entity.updatedBy = actor;
        return entity;
    }

    public static PatientEntity createImported(
            UUID organizationId,
            String displayName,
            Integer birthYear,
            String sex,
            String actor,
            String sourceSystem,
            UUID provenanceId) {
        PatientEntity entity = create(organizationId, null, displayName, birthYear, sex, actor);
        entity.sourceSystem = sourceSystem == null || sourceSystem.isBlank() ? "IMPORT" : sourceSystem;
        entity.provenanceId = provenanceId;
        return entity;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getFacilityId() {
        return facilityId;
    }

    public String getPseudonym() {
        return pseudonym;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Integer getBirthYear() {
        return birthYear;
    }

    public String getSex() {
        return sex;
    }

    public boolean isSynthetic() {
        return synthetic;
    }

    public String getSourceSystem() {
        return sourceSystem;
    }

    public UUID getProvenanceId() {
        return provenanceId;
    }
}
