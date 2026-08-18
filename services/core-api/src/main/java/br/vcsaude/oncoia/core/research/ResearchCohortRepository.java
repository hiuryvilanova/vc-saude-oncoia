package br.vcsaude.oncoia.core.research;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ResearchCohortRepository extends JpaRepository<ResearchCohortEntity, UUID> {

    List<ResearchCohortEntity> findByOrganizationIdAndProtocolIdOrderByCreatedAtDesc(UUID organizationId, UUID protocolId);

    Optional<ResearchCohortEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);
}
