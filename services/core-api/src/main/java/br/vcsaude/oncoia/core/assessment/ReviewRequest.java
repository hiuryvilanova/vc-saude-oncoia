package br.vcsaude.oncoia.core.assessment;

import jakarta.validation.constraints.NotBlank;

public record ReviewRequest(
        @NotBlank String decision,
        String justification,
        String finalPriority) {
}
