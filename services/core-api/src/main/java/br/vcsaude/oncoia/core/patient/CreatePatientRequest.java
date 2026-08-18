package br.vcsaude.oncoia.core.patient;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePatientRequest(
        @NotBlank @Size(max = 200) String displayName,
        Integer birthYear,
        String sex,
        UUID facilityId) {
}
