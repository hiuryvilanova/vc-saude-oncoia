package br.vcsaude.oncoia.core.research;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ResearchSilentRunRepository extends JpaRepository<ResearchSilentRunEntity, UUID> {

    List<ResearchSilentRunEntity> findByOrganizationIdAndCohortIdOrderByCreatedAtDesc(UUID organizationId, UUID cohortId);

    Optional<ResearchSilentRunEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);
}
