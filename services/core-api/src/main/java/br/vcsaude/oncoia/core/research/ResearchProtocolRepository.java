package br.vcsaude.oncoia.core.research;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ResearchProtocolRepository extends JpaRepository<ResearchProtocolEntity, UUID> {

    List<ResearchProtocolEntity> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);

    Optional<ResearchProtocolEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);

    long countByOrganizationId(UUID organizationId);
}
