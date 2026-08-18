package br.vcsaude.oncoia.core.outbox;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import br.vcsaude.oncoia.core.shared.Ids;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "outbox_event")
public class OutboxEventEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id")
    private UUID organizationId;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(name = "event_version", nullable = false)
    private int eventVersion = 1;

    @Column(name = "aggregate_id", nullable = false)
    private UUID aggregateId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private Map<String, Object> payload;

    @Column(name = "correlation_id")
    private String correlationId;

    @Column(name = "actor_id")
    private String actorId;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt = Instant.now();

    @Column(name = "published_at")
    private Instant publishedAt;

    public static OutboxEventEntity of(UUID organizationId, String type, UUID aggregateId, Map<String, Object> payload,
            String correlationId, String actor) {
        OutboxEventEntity entity = new OutboxEventEntity();
        entity.id = Ids.v7();
        entity.organizationId = organizationId;
        entity.eventType = type;
        entity.aggregateId = aggregateId;
        entity.payload = payload;
        entity.correlationId = correlationId;
        entity.actorId = actor;
        return entity;
    }

    public void markPublished(Instant publishedAt) {
        this.publishedAt = publishedAt;
    }

    public String getEventType() {
        return eventType;
    }

    public UUID getAggregateId() {
        return aggregateId;
    }

    public String getCorrelationId() {
        return correlationId;
    }
}
