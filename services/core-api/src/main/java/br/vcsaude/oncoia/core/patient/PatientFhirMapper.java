package br.vcsaude.oncoia.core.patient;

import java.util.List;
import java.util.Map;

final class PatientFhirMapper {

    private PatientFhirMapper() {
    }

    static Map<String, Object> toPatient(PatientEntity patient) {
        String gender = switch (patient.getSex() == null ? "" : patient.getSex().toUpperCase()) {
            case "FEMALE" -> "female";
            case "MALE" -> "male";
            case "OTHER" -> "other";
            default -> "unknown";
        };
        return Map.of(
                "resourceType", "Patient",
                "id", patient.getId().toString(),
                "meta", Map.of(
                        "tag", List.of(Map.of(
                                "system", "https://oncoia.local/synthetic",
                                "code", "synthetic",
                                "display", "Dado sintético de demonstração"))),
                "active", true,
                "gender", gender,
                "birthDate", patient.getBirthYear() == null ? "" : String.valueOf(patient.getBirthYear()),
                "name", List.of(Map.of("text", patient.getDisplayName())),
                "identifier", List.of(Map.of(
                        "system", "urn:oncoia:pseudonym",
                        "value", patient.getPseudonym())),
                "extension", List.of(Map.of(
                        "url", "https://oncoia.local/fhir/StructureDefinition/source-system",
                        "valueString", patient.getSourceSystem())));
    }
}
