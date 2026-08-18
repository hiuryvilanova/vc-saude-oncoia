package br.vcsaude.oncoia.core.rag;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.vcsaude.oncoia.core.audit.AuditService;
import br.vcsaude.oncoia.core.knowledge.KnowledgeIndexService;
import br.vcsaude.oncoia.core.knowledge.RetrievedChunk;
import br.vcsaude.oncoia.core.shared.security.TenantContext;

@Service
public class RagService {

    private final KnowledgeIndexService indexService;
    private final RagQueryPort ragQueryPort;
    private final RagSessionRepository sessions;
    private final AuditService auditService;

    public RagService(
            KnowledgeIndexService indexService,
            RagQueryPort ragQueryPort,
            RagSessionRepository sessions,
            AuditService auditService) {
        this.indexService = indexService;
        this.ragQueryPort = ragQueryPort;
        this.sessions = sessions;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public long countSessions() {
        return sessions.countByOrganizationId(TenantContext.requireOrganizationId());
    }

    @Transactional
    @PreAuthorize("hasAnyRole('CLINICAL_REVIEWER','RESEARCHER','KNOWLEDGE_CURATOR','ORGANIZATION_ADMIN','SYSTEM_ADMIN')")
    public RagQueryResponse ask(RagQueryRequest request) {
        UUID org = TenantContext.requireOrganizationId();
        String actor = TenantContext.actor();
        indexService.ensureCurrentOrganizationIndexed();
        List<RetrievedChunk> retrieved = retrieveIfSafe(request.question());
        List<ExtractiveRagEngine.RagCandidate> candidates = retrieved.stream()
                .map(chunk -> new ExtractiveRagEngine.RagCandidate(
                        chunk.chunkId(),
                        chunk.content(),
                        chunk.documentTitle(),
                        chunk.versionLabel(),
                        chunk.issuer(),
                        Math.max(0.0, chunk.cosine()) + chunk.ftsRank()))
                .toList();
        ExtractiveRagEngine.RagEngineResult result = ragQueryPort.evaluate(request.question(), candidates);
        RagSessionEntity session = sessions.save(RagSessionEntity.of(org, request.question(), result, actor));
        auditService.record(org, actor, "RAG_QUERY_" + result.status(), "RagSession", session.getId(), "SUCCESS");
        return RagQueryResponse.from(session);
    }

    private List<RetrievedChunk> retrieveIfSafe(String question) {
        if (br.vcsaude.oncoia.core.knowledge.DocumentChunker.looksLikeInjection(question)) {
            return List.of();
        }
        return indexService.search(question, 12);
    }
}
