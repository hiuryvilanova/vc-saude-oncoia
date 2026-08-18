package br.vcsaude.oncoia.core.knowledge;

import java.util.UUID;

public record KnowledgeDocumentResponse(
        UUID id,
        String title,
        String corpus,
        String cancerType,
        String jurisdiction,
        String issuer,
        String status,
        boolean synthetic,
        String versionLabel,
        String versionStatus,
        boolean indexed) {

    public static KnowledgeDocumentResponse from(KnowledgeDocumentEntity entity) {
        KnowledgeDocumentVersionEntity version = entity.currentVersion();
        return new KnowledgeDocumentResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getCorpus(),
                entity.getCancerType(),
                entity.getJurisdiction(),
                entity.getIssuer(),
                entity.getStatus(),
                entity.isSynthetic(),
                version.getVersionLabel(),
                version.getStatus(),
                version.getIndexedAt() != null);
    }
}
