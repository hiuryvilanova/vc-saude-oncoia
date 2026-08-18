package br.vcsaude.oncoia.core.timeline;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateDiagnosticReportRequest(
        @NotBlank String modality,
        Integer birads,
        String summary,
        @NotNull LocalDate observedOn) {
}
