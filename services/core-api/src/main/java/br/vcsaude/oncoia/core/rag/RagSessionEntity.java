package br.vcsaude.oncoia.core.rag;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.vcsaude.oncoia.core.shared.Ids;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "rag_session")
public class RagSessionEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private String question;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private String answer;

    @Column(name = "model_key", nullable = false)
    private String modelKey = ExtractiveRagEngine.MODEL_KEY;

    @Column(name = "model_version", nullable = false)
    private String modelVersion = ExtractiveRagEngine.MODEL_VERSION;

    @Column(name = "blocked_reason")
    private String blockedReason;

    @Column(nullable = false)
    private boolean synthetic = true;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "created_by")
    private String createdBy;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RagCitationEntity> citations = new ArrayList<>();

    public static RagSessionEntity of(
            UUID organizationId,
            String question,
            ExtractiveRagEngine.RagEngineResult result,
            String actor) {
        RagSessionEntity entity = new RagSessionEntity();
        entity.id = Ids.v7();
        entity.organizationId = organizationId;
        entity.question = question;
        entity.status = result.status();
        entity.answer = result.answer();
        entity.blockedReason = result.blockedReason();
        entity.createdBy = actor;
        for (ExtractiveRagEngine.RagCitationView citation : result.citations()) {
            entity.citations.add(RagCitationEntity.of(entity, citation));
        }
        return entity;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public String getQuestion() {
        return question;
    }

    public String getStatus() {
        return status;
    }

    public String getAnswer() {
        return answer;
    }

    public String getModelKey() {
        return modelKey;
    }

    public String getModelVersion() {
        return modelVersion;
    }

    public String getBlockedReason() {
        return blockedReason;
    }

    public boolean isSynthetic() {
        return synthetic;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<RagCitationEntity> getCitations() {
        return citations;
    }
}

@Entity
@Table(name = "rag_citation")
class RagCitationEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private RagSessionEntity session;

    @Column(name = "chunk_id", nullable = false)
    private UUID chunkId;

    @Column(name = "document_title", nullable = false)
    private String documentTitle;

    @Column(name = "version_label", nullable = false)
    private String versionLabel;

    @Column(nullable = false)
    private String issuer;

    @Column(nullable = false)
    private String snippet;

    @Column(nullable = false)
    private double score;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    static RagCitationEntity of(RagSessionEntity session, ExtractiveRagEngine.RagCitationView citation) {
        RagCitationEntity entity = new RagCitationEntity();
        entity.id = Ids.v7();
        entity.organizationId = session.getOrganizationId();
        entity.session = session;
        entity.chunkId = citation.chunkId();
        entity.documentTitle = citation.documentTitle();
        entity.versionLabel = citation.versionLabel();
        entity.issuer = citation.issuer();
        entity.snippet = citation.snippet();
        entity.score = citation.score();
        return entity;
    }

    UUID getChunkId() {
        return chunkId;
    }

    String getDocumentTitle() {
        return documentTitle;
    }

    String getVersionLabel() {
        return versionLabel;
    }

    String getIssuer() {
        return issuer;
    }

    String getSnippet() {
        return snippet;
    }

    double getScore() {
        return score;
    }
}
