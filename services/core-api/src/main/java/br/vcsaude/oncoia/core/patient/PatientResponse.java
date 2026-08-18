package br.vcsaude.oncoia.core.patient;

import java.util.UUID;

public record PatientResponse(
        UUID id,
        UUID organizationId,
        String pseudonym,
        String displayName,
        Integer birthYear,
        String sex,
        boolean synthetic,
        String disclaimer) {

    public static PatientResponse from(PatientEntity entity) {
        return new PatientResponse(
                entity.getId(),
                entity.getOrganizationId(),
                entity.getPseudonym(),
                entity.getDisplayName(),
                entity.getBirthYear(),
                entity.getSex(),
                entity.isSynthetic(),
                "Todos os pacientes, exames, avaliações e resultados apresentados são sintéticos.");
    }
}
