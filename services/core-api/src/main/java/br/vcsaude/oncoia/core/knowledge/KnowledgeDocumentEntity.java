package br.vcsaude.oncoia.core.knowledge;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.vcsaude.oncoia.core.shared.Ids;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "knowledge_document")
public class KnowledgeDocumentEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String corpus;

    @Column(name = "cancer_type", nullable = false)
    private String cancerType = "BREAST";

    @Column(nullable = false)
    private String jurisdiction = "BR-MA-CAXIAS-SYNTHETIC";

    @Column(nullable = false)
    private String issuer;

    @Column(name = "source_url")
    private String sourceUrl;

    @Column(name = "mime_type", nullable = false)
    private String mimeType = "text/plain";

    @Column(nullable = false)
    private String status = "DRAFT";

    @Column(nullable = false)
    private boolean synthetic = true;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @Column(name = "updated_by")
    private String updatedBy;

    @Version
    private Long version;

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true)
    @jakarta.persistence.OrderBy("createdAt ASC")
    private List<KnowledgeDocumentVersionEntity> versions = new ArrayList<>();

    public static KnowledgeDocumentEntity draft(
            UUID organizationId,
            String title,
            String corpus,
            String cancerType,
            String jurisdiction,
            String issuer,
            String bodyText,
            String versionLabel,
            String actor) {
        KnowledgeDocumentEntity entity = new KnowledgeDocumentEntity();
        entity.id = Ids.v7();
        entity.organizationId = organizationId;
        entity.title = title;
        entity.corpus = corpus;
        entity.cancerType = cancerType == null || cancerType.isBlank() ? "BREAST" : cancerType;
        entity.jurisdiction = jurisdiction == null || jurisdiction.isBlank()
                ? "BR-MA-CAXIAS-SYNTHETIC"
                : jurisdiction;
        entity.issuer = issuer;
        entity.createdBy = actor;
        entity.updatedBy = actor;
        entity.versions.add(KnowledgeDocumentVersionEntity.pending(entity, bodyText, versionLabel, actor));
        return entity;
    }

    public void approve(String actor) {
        this.status = "APPROVED";
        this.updatedBy = actor;
        this.updatedAt = Instant.now();
        currentVersion().approve(actor);
    }

    public KnowledgeDocumentVersionEntity currentVersion() {
        return versions.getLast();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public String getTitle() {
        return title;
    }

    public String getCorpus() {
        return corpus;
    }

    public String getCancerType() {
        return cancerType;
    }

    public String getJurisdiction() {
        return jurisdiction;
    }

    public String getIssuer() {
        return issuer;
    }

    public String getStatus() {
        return status;
    }

    public boolean isSynthetic() {
        return synthetic;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<KnowledgeDocumentVersionEntity> getVersions() {
        return versions;
    }
}

@Entity
@Table(name = "knowledge_document_version")
class KnowledgeDocumentVersionEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @jakarta.persistence.ManyToOne(optional = false)
    @jakarta.persistence.JoinColumn(name = "document_id", nullable = false)
    private KnowledgeDocumentEntity document;

    @Column(name = "version_label", nullable = false)
    private String versionLabel;

    @Column(name = "body_text", nullable = false)
    private String bodyText;

    @Column(name = "object_key")
    private String objectKey;

    @Column(name = "storage_backend", nullable = false)
    private String storageBackend = "postgres";

    @Column(name = "checksum_sha256", nullable = false)
    private String checksumSha256;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom = LocalDate.now();

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    @Column(nullable = false)
    private String status = "PENDING_APPROVAL";

    @Column(name = "approved_at")
    private Instant approvedAt;

    @Column(name = "approved_by")
    private String approvedBy;

    @Column(name = "indexed_at")
    private Instant indexedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "created_by")
    private String createdBy;

    static KnowledgeDocumentVersionEntity pending(
            KnowledgeDocumentEntity document, String bodyText, String versionLabel, String actor) {
        KnowledgeDocumentVersionEntity entity = new KnowledgeDocumentVersionEntity();
        entity.id = Ids.v7();
        entity.organizationId = document.getOrganizationId();
        entity.document = document;
        entity.versionLabel = versionLabel == null || versionLabel.isBlank() ? "1.0.0-demo" : versionLabel;
        entity.bodyText = bodyText;
        entity.checksumSha256 = HashEmbedding.sha256Hex(bodyText);
        entity.createdBy = actor;
        return entity;
    }

    void approve(String actor) {
        this.status = "APPROVED";
        this.approvedAt = Instant.now();
        this.approvedBy = actor;
    }

    void markIndexed() {
        this.indexedAt = Instant.now();
    }

    UUID getId() {
        return id;
    }

    UUID getDocumentId() {
        return document.getId();
    }

    String getVersionLabel() {
        return versionLabel;
    }

    String getBodyText() {
        return bodyText;
    }

    String getObjectKey() {
        return objectKey;
    }

    String getStorageBackend() {
        return storageBackend;
    }

    void storedAt(String objectKey) {
        this.objectKey = objectKey;
        this.storageBackend = objectKey == null || objectKey.isBlank() ? "postgres" : "s3";
    }

    String getStatus() {
        return status;
    }

    Instant getIndexedAt() {
        return indexedAt;
    }

    Instant getApprovedAt() {
        return approvedAt;
    }
}
