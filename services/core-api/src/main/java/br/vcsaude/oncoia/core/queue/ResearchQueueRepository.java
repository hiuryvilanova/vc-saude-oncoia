package br.vcsaude.oncoia.core.queue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ResearchQueueRepository extends JpaRepository<ResearchQueueEntity, UUID> {

    List<ResearchQueueEntity> findByOrganizationId(UUID organizationId);

    Optional<ResearchQueueEntity> findFirstByOrganizationIdAndCancerTypeAndStatus(UUID organizationId, String cancerType, String status);
}
