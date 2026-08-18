package br.vcsaude.oncoia.core.audit;

import java.time.Instant;
import java.util.UUID;

import br.vcsaude.oncoia.core.shared.Ids;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "audit_event")
public class AuditEventEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id")
    private UUID organizationId;

    private String actor;

    @Column(nullable = false)
    private String action;

    @Column(name = "resource_type", nullable = false)
    private String resourceType;

    @Column(name = "resource_id")
    private UUID resourceId;

    @Column(nullable = false)
    private String result;

    @Column(name = "correlation_id")
    private String correlationId;

    private String ip;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public static AuditEventEntity of(UUID organizationId, String actor, String action, String resourceType,
            UUID resourceId, String result, String correlationId) {
        AuditEventEntity entity = new AuditEventEntity();
        entity.id = Ids.v7();
        entity.organizationId = organizationId;
        entity.actor = actor;
        entity.action = action;
        entity.resourceType = resourceType;
        entity.resourceId = resourceId;
        entity.result = result;
        entity.correlationId = correlationId;
        entity.createdAt = Instant.now();
        return entity;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public String getActor() {
        return actor;
    }

    public String getAction() {
        return action;
    }

    public String getResourceType() {
        return resourceType;
    }

    public UUID getResourceId() {
        return resourceId;
    }

    public String getResult() {
        return result;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
