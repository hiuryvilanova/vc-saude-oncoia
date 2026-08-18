package br.vcsaude.oncoia.core.interop;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ImportRequest(
        @NotBlank @Size(max = 20) String format,
        @NotBlank @Size(max = 80) String sourceSystem,
        @NotBlank String payload) {
}
