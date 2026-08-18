package br.vcsaude.oncoia.core.rag;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RagQueryRequest(@NotBlank @Size(max = 2000) String question) {
}
