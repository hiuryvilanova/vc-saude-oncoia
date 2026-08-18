package br.vcsaude.oncoia.core.patient;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.context.annotation.Lazy;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.vcsaude.oncoia.core.audit.AuditService;
import br.vcsaude.oncoia.core.outbox.OutboxService;
import br.vcsaude.oncoia.core.shared.domain.DomainException;
import br.vcsaude.oncoia.core.shared.security.TenantContext;
import br.vcsaude.oncoia.core.timeline.TimelineService;

@Service
public class PatientService {

    private final PatientRepository patients;
    private final TimelineService timelineService;
    private final AuditService auditService;
    private final OutboxService outboxService;

    public PatientService(
            PatientRepository patients,
            @Lazy TimelineService timelineService,
            AuditService auditService,
            OutboxService outboxService) {
        this.patients = patients;
        this.timelineService = timelineService;
        this.auditService = auditService;
        this.outboxService = outboxService;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('CLINICAL_REVIEWER','REGULATION_ANALYST','ORGANIZATION_ADMIN','AUDITOR','RESEARCHER','DATA_STEWARD','SYSTEM_ADMIN')")
    public List<PatientResponse> list() {
        UUID org = TenantContext.requireOrganizationId();
        return patients.findByOrganizationIdOrderByCreatedAtDesc(org).stream().map(PatientResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public PatientEntity require(UUID id) {
        UUID org = TenantContext.requireOrganizationId();
        return patients.findByIdAndOrganizationId(id, org)
                .orElseThrow(() -> DomainException.notFound("Participante não encontrado nesta organização."));
    }

    @Transactional(readOnly = true)
    public List<PatientEntity> requireAll(Collection<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        UUID org = TenantContext.requireOrganizationId();
        List<PatientEntity> found = patients.findByOrganizationIdAndIdIn(org, ids);
        if (found.size() != new HashSet<>(ids).size()) {
            throw DomainException.notFound("Participante não encontrado nesta organização.");
        }
        return found;
    }

    @Transactional(readOnly = true)
    public long countCurrentOrganization() {
        return patients.countByOrganizationId(TenantContext.requireOrganizationId());
    }

    @Transactional(readOnly = true)
    public long countNonSynthetic() {
        return patients.countByOrganizationIdAndSynthetic(TenantContext.requireOrganizationId(), false);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> exportFhir(UUID id) {
        return PatientFhirMapper.toPatient(require(id));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('CLINICAL_REVIEWER','ORGANIZATION_ADMIN','DATA_STEWARD','SYSTEM_ADMIN')")
    public PatientResponse create(CreatePatientRequest request) {
        UUID org = TenantContext.requireOrganizationId();
        String actor = TenantContext.actor();
        PatientEntity entity = PatientEntity.create(org, request.facilityId(), request.displayName(), request.birthYear(),
                request.sex(), actor);
        patients.save(entity);
        timelineService.append(
                entity.getId(),
                "REGISTRATION",
                LocalDate.now(),
                "Participante sintético registrado",
                entity.getPseudonym(),
                entity.getId());
        auditService.record(org, actor, "PATIENT_REGISTERED", "Patient", entity.getId(), "SUCCESS");
        outboxService.publish("PatientRegistered", entity.getId(), Map.of("synthetic", true));
        return PatientResponse.from(entity);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('DATA_STEWARD','ORGANIZATION_ADMIN','SYSTEM_ADMIN')")
    public PatientResponse importSynthetic(
            String displayName, Integer birthYear, String sex, String sourceSystem, UUID provenanceId) {
        UUID org = TenantContext.requireOrganizationId();
        String actor = TenantContext.actor();
        PatientEntity entity = PatientEntity.createImported(org, displayName, birthYear, sex, actor, sourceSystem, provenanceId);
        patients.save(entity);
        return PatientResponse.from(entity);
    }
}
