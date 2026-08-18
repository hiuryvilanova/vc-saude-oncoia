package br.vcsaude.oncoia.core.interop;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.vcsaude.oncoia.core.audit.AuditService;
import br.vcsaude.oncoia.core.patient.PatientResponse;
import br.vcsaude.oncoia.core.patient.PatientService;
import br.vcsaude.oncoia.core.shared.domain.DomainException;
import br.vcsaude.oncoia.core.shared.security.TenantContext;
import br.vcsaude.oncoia.core.timeline.TimelineService;

@Service
public class ImportService {

    private final ImportJobRepository jobs;
    private final PatientService patients;
    private final TimelineService timeline;
    private final AuditService auditService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ImportService(
            ImportJobRepository jobs,
            PatientService patients,
            TimelineService timeline,
            AuditService auditService) {
        this.jobs = jobs;
        this.patients = patients;
        this.timeline = timeline;
        this.auditService = auditService;
    }

    @Transactional
    @PreAuthorize("hasAnyRole('DATA_STEWARD','ORGANIZATION_ADMIN','SYSTEM_ADMIN')")
    public ImportJobResponse importPayload(ImportRequest request) {
        UUID org = TenantContext.requireOrganizationId();
        String actor = TenantContext.actor();
        String format = request.format().trim().toUpperCase(Locale.ROOT);
        if (!List.of("CSV", "JSON", "FHIR").contains(format)) {
            throw DomainException.badRequest("unsupported-format", "Formato suportado: CSV, JSON ou FHIR.");
        }
        ImportJobEntity job = ImportJobEntity.start(org, format, request.sourceSystem(), actor);
        List<ImportedRow> rows = switch (format) {
            case "CSV" -> parseCsv(request.payload());
            case "JSON" -> parseJson(request.payload());
            default -> parseFhir(request.payload());
        };
        List<UUID> accepted = new ArrayList<>();
        int rejected = 0;
        for (ImportedRow row : rows) {
            if (row.displayName() == null || row.displayName().isBlank()) {
                rejected++;
                job.addIssue("MISSING_DISPLAY_NAME", "Participante sem nome fictício.", row.excerpt());
                continue;
            }
            PatientResponse patient = patients.importSynthetic(
                    row.displayName(), row.birthYear(), row.sex(), request.sourceSystem(), job.getId());
            timeline.append(
                    patient.id(),
                    "IMPORT",
                    java.time.LocalDate.now(),
                    "Participante sintético importado",
                    format,
                    job.getId());
            accepted.add(patient.id());
        }
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("acceptedIds", accepted.stream().map(UUID::toString).toList());
        report.put("synthetic", true);
        job.complete(accepted.size(), rejected, report);
        jobs.save(job);
        auditService.record(org, actor, "IMPORT_JOB_" + job.getStatus(), "ImportJob", job.getId(), "SUCCESS");
        return ImportJobResponse.from(job);
    }

    private List<ImportedRow> parseCsv(String payload) {
        List<ImportedRow> rows = new ArrayList<>();
        String[] lines = payload.replace("\r\n", "\n").split("\n");
        int start = 0;
        if (lines.length > 0 && lines[0].toLowerCase(Locale.ROOT).contains("displayname")) {
            start = 1;
        }
        for (int i = start; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split(",", -1);
            String name = parts.length > 0 ? parts[0].trim() : "";
            Integer year = parts.length > 1 ? parseYear(parts[1]) : null;
            String sex = parts.length > 2 ? blankToNull(parts[2]) : null;
            rows.add(new ImportedRow(name, year, sex, line));
        }
        return rows;
    }

    private List<ImportedRow> parseJson(String payload) {
        try {
            List<Map<String, Object>> items = objectMapper.readValue(payload, new TypeReference<>() {
            });
            List<ImportedRow> rows = new ArrayList<>();
            for (Map<String, Object> item : items) {
                rows.add(new ImportedRow(
                        stringValue(item.get("displayName")),
                        parseYear(item.get("birthYear")),
                        stringValue(item.get("sex")),
                        item.toString()));
            }
            return rows;
        } catch (Exception ex) {
            throw DomainException.badRequest("invalid-json", "JSON de importação inválido.");
        }
    }

    @SuppressWarnings("unchecked")
    private List<ImportedRow> parseFhir(String payload) {
        try {
            Map<String, Object> resource = objectMapper.readValue(payload, new TypeReference<>() {
            });
            List<Map<String, Object>> patients = new ArrayList<>();
            if ("Bundle".equals(resource.get("resourceType"))) {
                Object entry = resource.get("entry");
                if (entry instanceof List<?> list) {
                    for (Object item : list) {
                        if (item instanceof Map<?, ?> map && map.get("resource") instanceof Map<?, ?> nested) {
                            patients.add((Map<String, Object>) nested);
                        }
                    }
                }
            } else if ("Patient".equals(resource.get("resourceType"))) {
                patients.add(resource);
            } else {
                throw DomainException.badRequest("invalid-fhir", "Recurso FHIR sintético deve ser Patient ou Bundle.");
            }
            List<ImportedRow> rows = new ArrayList<>();
            for (Map<String, Object> patient : patients) {
                rows.add(fromFhirPatient(patient));
            }
            return rows;
        } catch (DomainException ex) {
            throw ex;
        } catch (Exception ex) {
            throw DomainException.badRequest("invalid-fhir", "Payload FHIR sintético inválido.");
        }
    }

    @SuppressWarnings("unchecked")
    private static ImportedRow fromFhirPatient(Map<String, Object> patient) {
        String name = null;
        Object names = patient.get("name");
        if (names instanceof List<?> list && !list.isEmpty() && list.getFirst() instanceof Map<?, ?> first) {
            Map<String, Object> map = (Map<String, Object>) first;
            name = stringValue(map.get("text"));
            if (name == null && map.get("given") instanceof List<?> given && !given.isEmpty()) {
                name = String.valueOf(given.getFirst());
            }
        }
        Integer year = null;
        String birthDate = stringValue(patient.get("birthDate"));
        if (birthDate != null && birthDate.length() >= 4) {
            year = parseYear(birthDate.substring(0, 4));
        }
        String gender = stringValue(patient.get("gender"));
        String sex = gender == null ? null : gender.toUpperCase(Locale.ROOT);
        if ("FEMALE".equals(sex) || "MALE".equals(sex) || "OTHER".equals(sex) || "UNKNOWN".equals(sex) || sex == null) {
            // keep
        } else if ("female".equalsIgnoreCase(gender)) {
            sex = "FEMALE";
        } else if ("male".equalsIgnoreCase(gender)) {
            sex = "MALE";
        }
        return new ImportedRow(name, year, sex, patient.toString());
    }

    private static Integer parseYear(Object value) {
        if (value == null || value.toString().isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(value.toString().trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static String stringValue(Object value) {
        return value == null ? null : value.toString();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private record ImportedRow(String displayName, Integer birthYear, String sex, String excerpt) {
    }
}
