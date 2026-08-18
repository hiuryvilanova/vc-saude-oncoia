package br.vcsaude.oncoia.core.rag;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RagQueryResponse(
        UUID id,
        String question,
        String status,
        String answer,
        String blockedReason,
        String modelKey,
        String modelVersion,
        boolean synthetic,
        String disclaimer,
        List<CitationView> citations,
        Instant createdAt) {

    public static RagQueryResponse from(RagSessionEntity entity) {
        return new RagQueryResponse(
                entity.getId(),
                entity.getQuestion(),
                entity.getStatus(),
                entity.getAnswer(),
                entity.getBlockedReason(),
                entity.getModelKey(),
                entity.getModelVersion(),
                entity.isSynthetic(),
                "O RAG recupera trechos rastreáveis. Não calcula risco e não substitui revisão profissional.",
                entity.getCitations().stream()
                        .map(item -> new CitationView(
                                item.getChunkId(),
                                item.getDocumentTitle(),
                                item.getVersionLabel(),
                                item.getIssuer(),
                                item.getSnippet(),
                                item.getScore()))
                        .toList(),
                entity.getCreatedAt());
    }

    public record CitationView(
            UUID chunkId,
            String documentTitle,
            String versionLabel,
            String issuer,
            String snippet,
            double score) {
    }
}
