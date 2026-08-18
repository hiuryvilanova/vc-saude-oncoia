package br.vcsaude.oncoia.core.knowledge;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateKnowledgeDocumentRequest(
        @NotBlank @Size(max = 300) String title,
        @NotBlank @Size(max = 40) String corpus,
        @NotBlank @Size(max = 200) String issuer,
        @NotBlank String bodyText,
        String versionLabel,
        String cancerType,
        String jurisdiction) {
}
