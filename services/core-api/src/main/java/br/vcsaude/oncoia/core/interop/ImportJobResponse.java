package br.vcsaude.oncoia.core.interop;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record ImportJobResponse(
        UUID id,
        String format,
        String status,
        int acceptedCount,
        int rejectedCount,
        String sourceSystem,
        boolean synthetic,
        Map<String, Object> report,
        List<IssueView> issues,
        String disclaimer,
        Instant createdAt) {

    public static ImportJobResponse from(ImportJobEntity entity) {
        return new ImportJobResponse(
                entity.getId(),
                entity.getFormat(),
                entity.getStatus(),
                entity.getAcceptedCount(),
                entity.getRejectedCount(),
                entity.getSourceSystem(),
                entity.isSynthetic(),
                entity.getReport(),
                entity.getIssues().stream()
                        .map(item -> new IssueView(item.getCode(), item.getMessage(), item.getRawExcerpt()))
                        .toList(),
                "Importação de demonstração. Todos os registros são sintéticos. DICOM não é persistido no relacional.",
                entity.getCreatedAt());
    }

    public record IssueView(String code, String message, String rawExcerpt) {
    }
}
