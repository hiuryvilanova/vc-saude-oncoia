package br.vcsaude.oncoia.core.timeline;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.vcsaude.oncoia.core.audit.AuditService;
import br.vcsaude.oncoia.core.outbox.OutboxService;
import br.vcsaude.oncoia.core.patient.PatientService;
import br.vcsaude.oncoia.core.shared.security.TenantContext;

@Service
public class TimelineService {

    private final PatientService patientService;
    private final SymptomRepository symptoms;
    private final RiskFactorRepository riskFactors;
    private final DiagnosticReportRepository reports;
    private final TimelineEventRepository events;
    private final AuditService auditService;
    private final OutboxService outboxService;

    public TimelineService(
            PatientService patientService,
            SymptomRepository symptoms,
            RiskFactorRepository riskFactors,
            DiagnosticReportRepository reports,
            TimelineEventRepository events,
            AuditService auditService,
            OutboxService outboxService) {
        this.patientService = patientService;
        this.symptoms = symptoms;
        this.riskFactors = riskFactors;
        this.reports = reports;
        this.events = events;
        this.auditService = auditService;
        this.outboxService = outboxService;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('CLINICAL_REVIEWER','REGULATION_ANALYST','ORGANIZATION_ADMIN','AUDITOR','RESEARCHER','DATA_STEWARD','SYSTEM_ADMIN')")
    public List<TimelineEventResponse> timeline(UUID patientId) {
        UUID org = TenantContext.requireOrganizationId();
        patientService.require(patientId);
        return events.findByOrganizationIdAndPatientIdOrderByEventDateAsc(org, patientId).stream()
                .map(event -> new TimelineEventResponse(
                        event.getId(), event.getEventType(), event.getEventDate(), event.getTitle(), event.getDetail()))
                .toList();
    }

    @Transactional
    @PreAuthorize("hasAnyRole('CLINICAL_REVIEWER','DATA_STEWARD','SYSTEM_ADMIN')")
    public TimelineEventResponse addSymptom(UUID patientId, CreateSymptomRequest request) {
        UUID org = TenantContext.requireOrganizationId();
        patientService.require(patientId);
        SymptomEntity saved = symptoms.save(SymptomEntity.create(org, patientId, request.code(), request.description(),
                request.observedOn(), TenantContext.actor()));
        return record(org, patientId, "SYMPTOM", request.observedOn(), "Sintoma: " + request.description(), request.code(),
                saved.getId());
    }

    @Transactional
    @PreAuthorize("hasAnyRole('CLINICAL_REVIEWER','DATA_STEWARD','SYSTEM_ADMIN')")
    public TimelineEventResponse addRiskFactor(UUID patientId, CreateRiskFactorRequest request) {
        UUID org = TenantContext.requireOrganizationId();
        patientService.require(patientId);
        RiskFactorEntity saved = riskFactors.save(RiskFactorEntity.create(org, patientId, request.code(),
                request.description(), request.observedOn(), TenantContext.actor()));
        return record(org, patientId, "RISK_FACTOR", request.observedOn(), "Fator: " + request.description(), request.code(),
                saved.getId());
    }

    @Transactional
    @PreAuthorize("hasAnyRole('CLINICAL_REVIEWER','DATA_STEWARD','SYSTEM_ADMIN')")
    public TimelineEventResponse addReport(UUID patientId, CreateDiagnosticReportRequest request) {
        UUID org = TenantContext.requireOrganizationId();
        patientService.require(patientId);
        DiagnosticReportEntity saved = reports.save(DiagnosticReportEntity.create(org, patientId, request.modality(),
                request.birads(), request.summary(), request.observedOn(), TenantContext.actor()));
        String title = "Laudo sintético " + request.modality()
                + (request.birads() != null ? " BI-RADS " + request.birads() : "");
        return record(org, patientId, "DIAGNOSTIC_REPORT", request.observedOn(), title, request.summary(), saved.getId());
    }

    @Transactional
    public void append(UUID patientId, String type, LocalDate date, String title, String detail, UUID sourceId) {
        UUID org = TenantContext.requireOrganizationId();
        events.save(TimelineEventEntity.of(org, patientId, type, date, title, detail, sourceId));
    }

    @Transactional(readOnly = true)
    public ClinicalSnapshot clinicalSnapshot(UUID patientId) {
        return clinicalSnapshots(List.of(patientId)).get(patientId);
    }

    @Transactional(readOnly = true)
    public Map<UUID, ClinicalSnapshot> clinicalSnapshots(Collection<UUID> patientIds) {
        if (patientIds == null || patientIds.isEmpty()) {
            return Map.of();
        }
        UUID org = TenantContext.requireOrganizationId();
        Set<UUID> lump = symptoms.findByOrganizationIdAndPatientIdIn(org, patientIds).stream()
                .filter(item -> "BREAST_LUMP".equalsIgnoreCase(item.getCode()))
                .map(SymptomEntity::getPatientId)
                .collect(Collectors.toSet());
        Set<UUID> family = riskFactors.findByOrganizationIdAndPatientIdIn(org, patientIds).stream()
                .filter(item -> "FAMILY_HISTORY_BREAST".equalsIgnoreCase(item.getCode()))
                .map(RiskFactorEntity::getPatientId)
                .collect(Collectors.toSet());
        Map<UUID, Integer> birads = new HashMap<>();
        reports.findByOrganizationIdAndPatientIdIn(org, patientIds).stream()
                .sorted(Comparator
                        .comparing(DiagnosticReportEntity::getObservedOn, Comparator.nullsFirst(Comparator.naturalOrder()))
                        .thenComparing(DiagnosticReportEntity::getId))
                .forEach(report -> {
                    if (report.getBirads() != null) {
                        birads.put(report.getPatientId(), report.getBirads());
                    }
                });
        Map<UUID, LocalDate> index = new HashMap<>();
        events.findByOrganizationIdAndPatientIdInOrderByEventDateAsc(org, patientIds)
                .forEach(event -> index.putIfAbsent(event.getPatientId(), event.getEventDate()));
        Map<UUID, ClinicalSnapshot> snapshots = new LinkedHashMap<>();
        for (UUID patientId : new HashSet<>(patientIds)) {
            snapshots.put(
                    patientId,
                    new ClinicalSnapshot(
                            lump.contains(patientId),
                            family.contains(patientId),
                            birads.get(patientId),
                            index.get(patientId)));
        }
        return snapshots;
    }

    private TimelineEventResponse record(UUID org, UUID patientId, String type, LocalDate date, String title, String detail,
            UUID sourceId) {
        TimelineEventEntity event = events.save(TimelineEventEntity.of(org, patientId, type, date, title, detail, sourceId));
        auditService.record(org, TenantContext.actor(), "CLINICAL_DATA_RECEIVED", type, sourceId, "SUCCESS");
        outboxService.publish("ClinicalDataReceived", patientId, Map.of("eventType", type, "synthetic", true));
        return new TimelineEventResponse(event.getId(), event.getEventType(), event.getEventDate(), event.getTitle(),
                event.getDetail());
    }
}
