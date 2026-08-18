package br.vcsaude.oncoia.core.audit;

import java.time.Instant;
import java.util.UUID;

public record AuditEventResponse(
        UUID id,
        UUID organizationId,
        String actor,
        String action,
        String resourceType,
        UUID resourceId,
        String result,
        String correlationId,
        Instant createdAt) {
}
