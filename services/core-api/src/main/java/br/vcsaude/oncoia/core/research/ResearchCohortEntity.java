package br.vcsaude.oncoia.core.research;

import java.time.Instant;
import java.util.UUID;

import br.vcsaude.oncoia.core.shared.Ids;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "research_cohort")
public class ResearchCohortEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "protocol_id", nullable = false)
    private UUID protocolId;

    @Column(name = "min_birth_year")
    private Integer minBirthYear;

    @Column(name = "max_birth_year")
    private Integer maxBirthYear;

    private String sex;

    @Column(name = "member_count", nullable = false)
    private int memberCount;

    @Column(nullable = false)
    private String status = "OPEN";

    @Column(name = "frozen_at")
    private Instant frozenAt;

    @Column(name = "frozen_by")
    private String frozenBy;

    @Column(nullable = false)
    private boolean synthetic = true;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "created_by")
    private String createdBy;

    public static ResearchCohortEntity open(
            UUID organizationId,
            UUID protocolId,
            Integer minBirthYear,
            Integer maxBirthYear,
            String sex,
            int memberCount,
            String actor) {
        ResearchCohortEntity entity = new ResearchCohortEntity();
        entity.id = Ids.v7();
        entity.organizationId = organizationId;
        entity.protocolId = protocolId;
        entity.minBirthYear = minBirthYear;
        entity.maxBirthYear = maxBirthYear;
        entity.sex = sex;
        entity.memberCount = memberCount;
        entity.createdBy = actor;
        return entity;
    }

    public void freeze(String actor) {
        if ("FROZEN".equals(status)) {
            return;
        }
        this.status = "FROZEN";
        this.frozenAt = Instant.now();
        this.frozenBy = actor;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getProtocolId() {
        return protocolId;
    }

    public Integer getMinBirthYear() {
        return minBirthYear;
    }

    public Integer getMaxBirthYear() {
        return maxBirthYear;
    }

    public String getSex() {
        return sex;
    }

    public int getMemberCount() {
        return memberCount;
    }

    public String getStatus() {
        return status;
    }

    public Instant getFrozenAt() {
        return frozenAt;
    }

    public boolean isFrozen() {
        return "FROZEN".equals(status);
    }

    public boolean isSynthetic() {
        return synthetic;
    }
}
