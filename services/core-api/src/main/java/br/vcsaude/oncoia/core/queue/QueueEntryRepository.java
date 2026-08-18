package br.vcsaude.oncoia.core.queue;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface QueueEntryRepository extends JpaRepository<QueueEntryEntity, UUID> {

    List<QueueEntryEntity> findByOrganizationIdAndQueueIdOrderByEnteredAtDesc(UUID organizationId, UUID queueId);

    long countByOrganizationId(UUID organizationId);
}
