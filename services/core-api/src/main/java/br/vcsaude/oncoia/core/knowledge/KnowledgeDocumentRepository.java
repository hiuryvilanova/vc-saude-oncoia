package br.vcsaude.oncoia.core.knowledge;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface KnowledgeDocumentRepository extends JpaRepository<KnowledgeDocumentEntity, UUID> {

    List<KnowledgeDocumentEntity> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);

    List<KnowledgeDocumentEntity> findByOrganizationIdAndStatusOrderByCreatedAtDesc(UUID organizationId, String status);

    Optional<KnowledgeDocumentEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);

    long countByOrganizationId(UUID organizationId);
}
