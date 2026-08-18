package br.vcsaude.oncoia.core.research;

import java.time.Instant;
import java.util.UUID;

import br.vcsaude.oncoia.core.shared.Ids;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "research_protocol")
public class ResearchProtocolEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private String title;

    @Column(name = "cancer_type", nullable = false)
    private String cancerType = "BREAST";

    @Column(name = "version_label", nullable = false)
    private String versionLabel = "0.1.0-rehearsal";

    @Column(name = "inclusion_note", nullable = false)
    private String inclusionNote;

    @Column(nullable = false)
    private String status = "DRAFT";

    @Column(name = "real_data", nullable = false)
    private boolean realData;

    @Column(nullable = false)
    private boolean synthetic = true;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "created_by")
    private String createdBy;

    public static ResearchProtocolEntity draft(
            UUID organizationId, String title, String cancerType, String inclusionNote, String actor) {
        ResearchProtocolEntity entity = new ResearchProtocolEntity();
        entity.id = Ids.v7();
        entity.organizationId = organizationId;
        entity.title = title;
        entity.cancerType = cancerType == null || cancerType.isBlank() ? "BREAST" : cancerType;
        entity.inclusionNote = inclusionNote;
        entity.status = "ACTIVE";
        entity.realData = false;
        entity.synthetic = true;
        entity.createdBy = actor;
        return entity;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public String getTitle() {
        return title;
    }

    public String getCancerType() {
        return cancerType;
    }

    public String getVersionLabel() {
        return versionLabel;
    }

    public String getInclusionNote() {
        return inclusionNote;
    }

    public String getStatus() {
        return status;
    }

    public boolean isRealData() {
        return realData;
    }

    public boolean isSynthetic() {
        return synthetic;
    }
}
