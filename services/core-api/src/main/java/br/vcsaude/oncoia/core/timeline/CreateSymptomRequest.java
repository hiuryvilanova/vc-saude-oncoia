package br.vcsaude.oncoia.core.timeline;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateSymptomRequest(@NotBlank String code, @NotBlank String description, @NotNull LocalDate observedOn) {
}
