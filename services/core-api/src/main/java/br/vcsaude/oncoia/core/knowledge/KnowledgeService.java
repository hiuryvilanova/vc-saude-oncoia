package br.vcsaude.oncoia.core.knowledge;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.vcsaude.oncoia.core.audit.AuditService;
import br.vcsaude.oncoia.core.shared.domain.DomainException;
import br.vcsaude.oncoia.core.shared.security.TenantContext;
import br.vcsaude.oncoia.core.shared.storage.ObjectStorage;

@Service
public class KnowledgeService {

    private final KnowledgeDocumentRepository documents;
    private final KnowledgeIndexService indexService;
    private final AuditService auditService;
    private final ObjectStorage objectStorage;

    public KnowledgeService(
            KnowledgeDocumentRepository documents,
            KnowledgeIndexService indexService,
            AuditService auditService,
            ObjectStorage objectStorage) {
        this.documents = documents;
        this.indexService = indexService;
        this.auditService = auditService;
        this.objectStorage = objectStorage;
    }

    @Transactional(readOnly = true)
    public long countDocuments() {
        return documents.countByOrganizationId(TenantContext.requireOrganizationId());
    }

    @Transactional
    public List<KnowledgeDocumentResponse> list() {
        UUID org = TenantContext.requireOrganizationId();
        indexService.ensureCurrentOrganizationIndexed();
        List<KnowledgeDocumentEntity> items = curator()
                ? documents.findByOrganizationIdOrderByCreatedAtDesc(org)
                : documents.findByOrganizationIdAndStatusOrderByCreatedAtDesc(org, "APPROVED");
        return items.stream().map(KnowledgeDocumentResponse::from).toList();
    }

    @Transactional
    @PreAuthorize("hasAnyRole('KNOWLEDGE_CURATOR','ORGANIZATION_ADMIN','SYSTEM_ADMIN')")
    public KnowledgeDocumentResponse create(CreateKnowledgeDocumentRequest request) {
        UUID org = TenantContext.requireOrganizationId();
        String actor = TenantContext.actor();
        KnowledgeDocumentEntity entity = KnowledgeDocumentEntity.draft(
                org,
                request.title(),
                request.corpus(),
                request.cancerType(),
                request.jurisdiction(),
                request.issuer(),
                request.bodyText(),
                request.versionLabel(),
                actor);
        documents.save(entity);
        if (objectStorage.enabled()) {
            String key = objectStorage.putKnowledgeText(
                    org, entity.getId(), entity.currentVersion().getId(), request.bodyText());
            entity.currentVersion().storedAt(key);
            documents.save(entity);
        }
        auditService.record(org, actor, "KNOWLEDGE_DOCUMENT_CREATED", "KnowledgeDocument", entity.getId(), "SUCCESS");
        return KnowledgeDocumentResponse.from(entity);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('KNOWLEDGE_CURATOR','SYSTEM_ADMIN')")
    public KnowledgeDocumentResponse approve(UUID id) {
        UUID org = TenantContext.requireOrganizationId();
        KnowledgeDocumentEntity entity = documents.findByIdAndOrganizationId(id, org)
                .orElseThrow(() -> DomainException.notFound("Documento de conhecimento não encontrado nesta organização."));
        String actor = TenantContext.actor();
        entity.approve(actor);
        documents.save(entity);
        indexService.index(entity);
        auditService.record(org, actor, "KNOWLEDGE_DOCUMENT_APPROVED", "KnowledgeDocument", entity.getId(), "SUCCESS");
        return KnowledgeDocumentResponse.from(entity);
    }

    private static boolean curator() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream().anyMatch(authority -> {
            String value = authority.getAuthority();
            return "ROLE_KNOWLEDGE_CURATOR".equals(value)
                    || "ROLE_ORGANIZATION_ADMIN".equals(value)
                    || "ROLE_SYSTEM_ADMIN".equals(value);
        });
    }
}
