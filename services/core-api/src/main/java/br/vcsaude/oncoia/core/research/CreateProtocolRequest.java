package br.vcsaude.oncoia.core.research;

import jakarta.validation.constraints.NotBlank;

public record CreateProtocolRequest(
        @NotBlank String title,
        String cancerType,
        @NotBlank String inclusionNote,
        boolean realData) {
}
