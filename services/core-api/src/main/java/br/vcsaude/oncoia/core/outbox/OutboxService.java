package br.vcsaude.oncoia.core.outbox;

import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.vcsaude.oncoia.core.shared.security.TenantContext;

@Service
public class OutboxService {

    private final OutboxEventRepository repository;

    public OutboxService(OutboxEventRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void publish(String type, UUID aggregateId, Map<String, Object> payload) {
        repository.save(OutboxEventEntity.of(
                TenantContext.organizationId(),
                type,
                aggregateId,
                payload,
                TenantContext.correlationId(),
                TenantContext.actor()));
    }
}
