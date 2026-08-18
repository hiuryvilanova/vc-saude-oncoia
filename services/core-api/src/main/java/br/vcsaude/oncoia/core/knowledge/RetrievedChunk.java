package br.vcsaude.oncoia.core.knowledge;

import java.util.UUID;

public record RetrievedChunk(
        UUID chunkId,
        UUID documentId,
        UUID versionId,
        String content,
        String documentTitle,
        String versionLabel,
        String issuer,
        double cosine,
        double ftsRank) {
}
