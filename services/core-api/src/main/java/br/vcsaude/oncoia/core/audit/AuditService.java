package br.vcsaude.oncoia.core.audit;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.vcsaude.oncoia.core.shared.security.TenantContext;

@Service
public class AuditService {

    private final AuditEventRepository repository;

    public AuditService(AuditEventRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('AUDITOR') or hasRole('SYSTEM_ADMIN')")
    public List<AuditEventResponse> list(int page, int size) {
        return repository
                .findByOrganizationIdOrderByCreatedAtDesc(
                        TenantContext.requireOrganizationId(),
                        PageRequest.of(page, Math.min(size, 100)))
                .stream()
                .map(event -> new AuditEventResponse(
                        event.getId(),
                        event.getOrganizationId(),
                        event.getActor(),
                        event.getAction(),
                        event.getResourceType(),
                        event.getResourceId(),
                        event.getResult(),
                        event.getCorrelationId(),
                        event.getCreatedAt()))
                .toList();
    }

    @Transactional
    public void record(UUID organizationId, String actor, String action, String resourceType, UUID resourceId, String result) {
        repository.save(AuditEventEntity.of(
                organizationId,
                actor,
                action,
                resourceType,
                resourceId,
                result,
                TenantContext.correlationId()));
    }
}
