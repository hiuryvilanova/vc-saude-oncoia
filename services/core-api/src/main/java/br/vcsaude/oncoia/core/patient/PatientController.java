package br.vcsaude.oncoia.core.patient;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.vcsaude.oncoia.core.timeline.CreateDiagnosticReportRequest;
import br.vcsaude.oncoia.core.timeline.CreateRiskFactorRequest;
import br.vcsaude.oncoia.core.timeline.CreateSymptomRequest;
import br.vcsaude.oncoia.core.timeline.TimelineEventResponse;
import br.vcsaude.oncoia.core.timeline.TimelineService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/patients")
public class PatientController {

    private final PatientService patientService;
    private final TimelineService timelineService;

    public PatientController(PatientService patientService, TimelineService timelineService) {
        this.patientService = patientService;
        this.timelineService = timelineService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CLINICAL_REVIEWER','REGULATION_ANALYST','ORGANIZATION_ADMIN','AUDITOR','RESEARCHER','DATA_STEWARD','SYSTEM_ADMIN')")
    public List<PatientResponse> list() {
        return patientService.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatientResponse create(@Valid @RequestBody CreatePatientRequest request) {
        return patientService.create(request);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLINICAL_REVIEWER','REGULATION_ANALYST','ORGANIZATION_ADMIN','AUDITOR','RESEARCHER','DATA_STEWARD','SYSTEM_ADMIN')")
    public PatientResponse get(@PathVariable UUID id) {
        return PatientResponse.from(patientService.require(id));
    }

    @GetMapping("/{id}/timeline")
    @PreAuthorize("hasAnyRole('CLINICAL_REVIEWER','REGULATION_ANALYST','ORGANIZATION_ADMIN','AUDITOR','RESEARCHER','DATA_STEWARD','SYSTEM_ADMIN')")
    public List<TimelineEventResponse> timeline(@PathVariable UUID id) {
        return timelineService.timeline(id);
    }

    @PostMapping("/{id}/symptoms")
    @ResponseStatus(HttpStatus.CREATED)
    public TimelineEventResponse symptom(@PathVariable UUID id, @Valid @RequestBody CreateSymptomRequest request) {
        return timelineService.addSymptom(id, request);
    }

    @PostMapping("/{id}/risk-factors")
    @ResponseStatus(HttpStatus.CREATED)
    public TimelineEventResponse riskFactor(@PathVariable UUID id, @Valid @RequestBody CreateRiskFactorRequest request) {
        return timelineService.addRiskFactor(id, request);
    }

    @PostMapping("/{id}/diagnostic-reports")
    @ResponseStatus(HttpStatus.CREATED)
    public TimelineEventResponse report(@PathVariable UUID id, @Valid @RequestBody CreateDiagnosticReportRequest request) {
        return timelineService.addReport(id, request);
    }
}
