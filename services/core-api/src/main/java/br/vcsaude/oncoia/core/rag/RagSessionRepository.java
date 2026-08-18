package br.vcsaude.oncoia.core.rag;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RagSessionRepository extends JpaRepository<RagSessionEntity, UUID> {

    long countByOrganizationId(UUID organizationId);
}
