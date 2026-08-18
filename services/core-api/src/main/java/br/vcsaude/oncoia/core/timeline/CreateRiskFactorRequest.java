package br.vcsaude.oncoia.core.timeline;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateRiskFactorRequest(@NotBlank String code, @NotBlank String description, @NotNull LocalDate observedOn) {
}
