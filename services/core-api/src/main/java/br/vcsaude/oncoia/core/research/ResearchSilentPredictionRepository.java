package br.vcsaude.oncoia.core.research;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ResearchSilentPredictionRepository extends JpaRepository<ResearchSilentPredictionEntity, UUID> {

    List<ResearchSilentPredictionEntity> findByOrganizationIdAndRunId(UUID organizationId, UUID runId);
}
