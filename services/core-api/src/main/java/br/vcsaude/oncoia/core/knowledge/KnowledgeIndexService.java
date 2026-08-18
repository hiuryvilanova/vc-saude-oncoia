package br.vcsaude.oncoia.core.knowledge;

import java.util.List;
import java.util.UUID;

import br.vcsaude.oncoia.core.shared.Ids;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.vcsaude.oncoia.core.shared.security.TenantContext;

@Service
public class KnowledgeIndexService {

    private final JdbcTemplate jdbc;
    private final KnowledgeDocumentRepository documents;

    public KnowledgeIndexService(JdbcTemplate jdbc, KnowledgeDocumentRepository documents) {
        this.jdbc = jdbc;
        this.documents = documents;
    }

    @Transactional
    public void index(KnowledgeDocumentEntity document) {
        KnowledgeDocumentVersionEntity version = document.currentVersion();
        jdbc.update("DELETE FROM knowledge_chunk WHERE version_id = ?", version.getId());
        List<String> chunks = DocumentChunker.chunk(version.getBodyText());
        int index = 0;
        for (String content : chunks) {
            float[] embedding = HashEmbedding.embed(content);
            jdbc.update(
                    """
                    INSERT INTO knowledge_chunk (
                        id, organization_id, document_id, version_id, chunk_index, content, embedding
                    ) VALUES (?, ?, ?, ?, ?, ?, CAST(? AS vector))
                    """,
                    Ids.v7(),
                    document.getOrganizationId(),
                    document.getId(),
                    version.getId(),
                    index++,
                    content,
                    HashEmbedding.toVectorLiteral(embedding));
        }
        version.markIndexed();
        documents.save(document);
    }

    @Transactional
    public void ensureCurrentOrganizationIndexed() {
        UUID org = TenantContext.requireOrganizationId();
        Boolean pending = jdbc.queryForObject(
                """
                SELECT EXISTS (
                    SELECT 1
                    FROM knowledge_document d
                    JOIN LATERAL (
                        SELECT v.status, v.indexed_at
                        FROM knowledge_document_version v
                        WHERE v.document_id = d.id
                        ORDER BY v.created_at DESC
                        LIMIT 1
                    ) current ON TRUE
                    WHERE d.organization_id = ?
                      AND d.status = 'APPROVED'
                      AND current.status = 'APPROVED'
                      AND current.indexed_at IS NULL
                )
                """,
                Boolean.class,
                org);
        if (!Boolean.TRUE.equals(pending)) {
            return;
        }
        List<KnowledgeDocumentEntity> approved = documents.findByOrganizationIdAndStatusOrderByCreatedAtDesc(org, "APPROVED");
        for (KnowledgeDocumentEntity document : approved) {
            KnowledgeDocumentVersionEntity version = document.currentVersion();
            if ("APPROVED".equals(version.getStatus()) && version.getIndexedAt() == null) {
                index(document);
            }
        }
    }

    @Transactional(readOnly = true)
    public List<RetrievedChunk> search(String question, int limit) {
        UUID org = TenantContext.requireOrganizationId();
        String vector = HashEmbedding.toVectorLiteral(HashEmbedding.embed(question));
        int candidateLimit = Math.max(limit * 4, 48);
        return jdbc.query(
                """
                WITH candidates AS (
                    SELECT c.id, c.document_id, c.version_id, c.content, c.embedding, c.search_vector
                    FROM knowledge_chunk c
                    JOIN knowledge_document d ON d.id = c.document_id AND d.status = 'APPROVED'
                    JOIN knowledge_document_version v ON v.id = c.version_id AND v.status = 'APPROVED'
                    WHERE c.organization_id = ?
                    ORDER BY c.embedding <=> CAST(? AS vector)
                    LIMIT ?
                )
                SELECT c.id, c.document_id, c.version_id, c.content, d.title, v.version_label, d.issuer,
                       (1 - (c.embedding <=> CAST(? AS vector))) AS cosine,
                       ts_rank(c.search_vector, plainto_tsquery('simple', ?)) AS fts
                FROM candidates c
                JOIN knowledge_document d ON d.id = c.document_id
                JOIN knowledge_document_version v ON v.id = c.version_id
                ORDER BY (
                    (1 - (c.embedding <=> CAST(? AS vector)))
                    + ts_rank(c.search_vector, plainto_tsquery('simple', ?))
                ) DESC
                LIMIT ?
                """,
                (rs, rowNum) -> new RetrievedChunk(
                        rs.getObject("id", UUID.class),
                        rs.getObject("document_id", UUID.class),
                        rs.getObject("version_id", UUID.class),
                        rs.getString("content"),
                        rs.getString("title"),
                        rs.getString("version_label"),
                        rs.getString("issuer"),
                        rs.getDouble("cosine"),
                        rs.getDouble("fts")),
                org,
                vector,
                candidateLimit,
                vector,
                question,
                vector,
                question,
                limit);
    }
}
