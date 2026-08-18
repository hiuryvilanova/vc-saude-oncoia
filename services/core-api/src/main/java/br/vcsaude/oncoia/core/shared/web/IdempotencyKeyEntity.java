package br.vcsaude.oncoia.core.shared.web;

import java.time.Instant;
import java.util.UUID;

import br.vcsaude.oncoia.core.shared.Ids;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "idempotency_key")
public class IdempotencyKeyEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private String actor;

    @Column(name = "idem_key", nullable = false)
    private String idemKey;

    @Column(name = "request_hash", nullable = false)
    private String requestHash;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "response_body", columnDefinition = "jsonb")
    private String responseBody;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt = Instant.now().plusSeconds(86_400);

    public static IdempotencyKeyEntity of(
            UUID organizationId, String actor, String idemKey, String requestHash, String responseBody) {
        IdempotencyKeyEntity entity = new IdempotencyKeyEntity();
        entity.id = Ids.v7();
        entity.organizationId = organizationId;
        entity.actor = actor;
        entity.idemKey = idemKey;
        entity.requestHash = requestHash;
        entity.responseBody = responseBody;
        entity.expiresAt = Instant.now().plusSeconds(86_400);
        return entity;
    }

    public boolean expired() {
        return expiresAt != null && Instant.now().isAfter(expiresAt);
    }

    public String getRequestHash() {
        return requestHash;
    }

    public String getResponseBody() {
        return responseBody;
    }
}
