package br.vcsaude.oncoia.core.research;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import br.vcsaude.oncoia.core.assessment.AssessmentService;
import br.vcsaude.oncoia.core.assessment.BreastDummyPredictor;
import br.vcsaude.oncoia.core.audit.AuditService;
import br.vcsaude.oncoia.core.patient.PatientResponse;
import br.vcsaude.oncoia.core.patient.PatientService;
import br.vcsaude.oncoia.core.shared.domain.DomainException;
import br.vcsaude.oncoia.core.shared.security.TenantContext;

@Service
public class ResearchService {

    private final ResearchProtocolRepository protocols;
    private final ResearchCohortRepository cohorts;
    private final ResearchCohortMemberRepository members;
    private final ResearchSilentRunRepository runs;
    private final ResearchSilentPredictionRepository predictions;
    private final PatientService patients;
    private final AssessmentService assessments;
    private final AuditService auditService;
    private final TransactionTemplate transactions;

    public ResearchService(
            ResearchProtocolRepository protocols,
            ResearchCohortRepository cohorts,
            ResearchCohortMemberRepository members,
            ResearchSilentRunRepository runs,
            ResearchSilentPredictionRepository predictions,
            PatientService patients,
            AssessmentService assessments,
            AuditService auditService,
            PlatformTransactionManager transactionManager) {
        this.protocols = protocols;
        this.cohorts = cohorts;
        this.members = members;
        this.runs = runs;
        this.predictions = predictions;
        this.patients = patients;
        this.assessments = assessments;
        this.auditService = auditService;
        this.transactions = new TransactionTemplate(transactionManager);
    }

    public ResearchResponses.GateResponse gate() {
        return new ResearchResponses.GateResponse(
                false,
                false,
                true,
                List.of("CEP/CONEP", "DPO", "jurídico", "RIPD", "base legal"),
                ResearchRules.GATE_DISCLAIMER);
    }

    @Transactional(readOnly = true)
    public long countProtocols() {
        return protocols.countByOrganizationId(TenantContext.requireOrganizationId());
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('RESEARCHER','CLINICAL_REVIEWER','DATA_STEWARD','ORGANIZATION_ADMIN','SYSTEM_ADMIN','MODEL_ADMIN')")
    public List<ResearchResponses.ProtocolResponse> listProtocols() {
        UUID org = TenantContext.requireOrganizationId();
        return protocols.findByOrganizationIdOrderByCreatedAtDesc(org).stream()
                .map(this::toProtocol)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('RESEARCHER','CLINICAL_REVIEWER','DATA_STEWARD','ORGANIZATION_ADMIN','SYSTEM_ADMIN','MODEL_ADMIN')")
    public ResearchResponses.ProtocolResponse getProtocol(UUID id) {
        return toProtocol(requireProtocol(id));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('RESEARCHER','CLINICAL_REVIEWER','ORGANIZATION_ADMIN','SYSTEM_ADMIN')")
    public ResearchResponses.ProtocolResponse createProtocol(CreateProtocolRequest request) {
        ResearchRules.forbidRealDataFlag(request.realData());
        ResearchRules.requireSyntheticOnly(patients.countNonSynthetic());
        UUID org = TenantContext.requireOrganizationId();
        String actor = TenantContext.actor();
        ResearchProtocolEntity entity = ResearchProtocolEntity.draft(
                org, request.title(), request.cancerType(), request.inclusionNote(), actor);
        protocols.save(entity);
        auditService.record(org, actor, "RESEARCH_PROTOCOL_CREATED", "ResearchProtocol", entity.getId(), "SUCCESS");
        return toProtocol(entity);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('RESEARCHER','CLINICAL_REVIEWER','DATA_STEWARD','SYSTEM_ADMIN')")
    public ResearchResponses.CohortResponse createCohort(UUID protocolId, CreateCohortRequest request) {
        ResearchRules.requireSyntheticOnly(patients.countNonSynthetic());
        ResearchProtocolEntity protocol = requireProtocol(protocolId);
        UUID org = TenantContext.requireOrganizationId();
        String actor = TenantContext.actor();
        List<PatientResponse> selected = patients.list().stream()
                .filter(PatientResponse::synthetic)
                .filter(item -> matches(item, request))
                .toList();
        if (selected.isEmpty()) {
            throw DomainException.unprocessable("empty-cohort", "Nenhum participante sintético atende aos critérios.");
        }
        ResearchCohortEntity cohort = ResearchCohortEntity.open(
                org,
                protocol.getId(),
                request.minBirthYear(),
                request.maxBirthYear(),
                request.sex(),
                selected.size(),
                actor);
        cohorts.save(cohort);
        members.saveAll(selected.stream()
                .map(item -> ResearchCohortMemberEntity.of(org, cohort.getId(), item.id(), item.birthYear(), item.sex()))
                .toList());
        auditService.record(org, actor, "RESEARCH_COHORT_BUILT", "ResearchCohort", cohort.getId(), "SUCCESS");
        return toCohort(cohort);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('RESEARCHER','CLINICAL_REVIEWER','SYSTEM_ADMIN')")
    public ResearchResponses.CohortResponse freeze(UUID cohortId) {
        ResearchCohortEntity cohort = requireCohort(cohortId);
        cohort.freeze(TenantContext.actor());
        cohorts.save(cohort);
        auditService.record(
                TenantContext.requireOrganizationId(),
                TenantContext.actor(),
                "RESEARCH_COHORT_FROZEN",
                "ResearchCohort",
                cohort.getId(),
                "SUCCESS");
        return toCohort(cohort);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('RESEARCHER','CLINICAL_REVIEWER','DATA_STEWARD','SYSTEM_ADMIN','MODEL_ADMIN')")
    public ResearchResponses.QualityResponse quality(UUID cohortId) {
        List<ResearchCohortMemberEntity> items = membersOf(cohortId);
        int missingBirth = (int) items.stream().filter(item -> item.getBirthYear() == null).count();
        int missingSex = (int) items.stream()
                .filter(item -> item.getSex() == null || item.getSex().isBlank())
                .count();
        int fields = items.size() * 2;
        double completeness = fields == 0 ? 0 : (fields - missingBirth - missingSex) / (double) fields;
        return new ResearchResponses.QualityResponse(
                cohortId,
                items.size(),
                missingBirth,
                missingSex,
                completeness,
                true,
                "Relatório de qualidade do ensaio sintético. Não é evidência de validação clínica.");
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('RESEARCHER','CLINICAL_REVIEWER','DATA_STEWARD','SYSTEM_ADMIN','MODEL_ADMIN')")
    public ResearchResponses.EquityResponse equity(UUID cohortId) {
        List<ResearchCohortMemberEntity> items = membersOf(cohortId);
        Map<String, Long> bySex = new LinkedHashMap<>();
        Map<String, Long> byAge = new LinkedHashMap<>();
        for (ResearchCohortMemberEntity item : items) {
            String sex = item.getSex() == null || item.getSex().isBlank() ? "UNKNOWN" : item.getSex();
            bySex.merge(sex, 1L, Long::sum);
            byAge.merge(ResearchRules.ageBand(item.getBirthYear()), 1L, Long::sum);
        }
        return new ResearchResponses.EquityResponse(
                cohortId,
                bySex,
                byAge,
                "Estratificação descritiva do laboratório sintético. Não é análise de equidade clínica nem AUROC.");
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('RESEARCHER','CLINICAL_REVIEWER','DATA_STEWARD','SYSTEM_ADMIN','MODEL_ADMIN')")
    public ResearchResponses.TemporalResponse temporal(UUID cohortId) {
        List<ResearchCohortMemberEntity> items = membersOf(cohortId);
        Integer median = ResearchRules.medianBirthYear(items.stream()
                .map(ResearchCohortMemberEntity::getBirthYear)
                .toList());
        return new ResearchResponses.TemporalResponse(
                cohortId,
                median,
                List.of(
                        arm("EARLIER", items.stream()
                                .filter(item -> "EARLIER".equals(ResearchRules.temporalArm(item.getBirthYear(), median)))
                                .toList()),
                        arm("LATER", items.stream()
                                .filter(item -> "LATER".equals(ResearchRules.temporalArm(item.getBirthYear(), median)))
                                .toList()),
                        arm("UNKNOWN", items.stream()
                                .filter(item -> "UNKNOWN".equals(ResearchRules.temporalArm(item.getBirthYear(), median)))
                                .toList())),
                "Partição temporal descritiva por ano de nascimento. Não é validação temporal clínica nem AUROC.");
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('RESEARCHER','CLINICAL_REVIEWER','DATA_STEWARD','SYSTEM_ADMIN','MODEL_ADMIN')")
    public ResearchResponses.ExternalResponse external(UUID cohortId) {
        List<ResearchCohortMemberEntity> items = membersOf(cohortId);
        return new ResearchResponses.ExternalResponse(
                cohortId,
                List.of(
                        arm("SITE_A", items.stream()
                                .filter(item -> "SITE_A".equals(ResearchRules.siteArm(item.getPatientId())))
                                .toList()),
                        arm("SITE_B", items.stream()
                                .filter(item -> "SITE_B".equals(ResearchRules.siteArm(item.getPatientId())))
                                .toList())),
                "Dois sítios simulados na mesma organização, sem cruzar tenant. Não é validação externa clínica.");
    }

    private static ResearchResponses.SplitArm arm(String name, List<ResearchCohortMemberEntity> items) {
        int missingBirth = (int) items.stream().filter(item -> item.getBirthYear() == null).count();
        int missingSex = (int) items.stream()
                .filter(item -> item.getSex() == null || item.getSex().isBlank())
                .count();
        return new ResearchResponses.SplitArm(name, items.size(), missingBirth, missingSex);
    }

    @PreAuthorize("hasAnyRole('RESEARCHER','CLINICAL_REVIEWER','MODEL_ADMIN','SYSTEM_ADMIN')")
    public ResearchResponses.SilentRunResponse runSilent(UUID cohortId, SilentEvaluationRequest request) {
        SilentPrep prep = transactions.execute(status -> prepareSilent(cohortId, request));
        Map<UUID, BreastDummyPredictor.DummyResult> results = assessments.inferPreviews(prep.patientIds(), prep.modelKey());
        return transactions.execute(status -> persistSilent(prep, results));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('RESEARCHER','CLINICAL_REVIEWER','MODEL_ADMIN','SYSTEM_ADMIN','AUDITOR')")
    public ResearchResponses.SilentRunResponse getSilent(UUID runId) {
        UUID org = TenantContext.requireOrganizationId();
        ResearchSilentRunEntity run = runs.findByIdAndOrganizationId(runId, org)
                .orElseThrow(() -> DomainException.notFound("Avaliação silenciosa não encontrada nesta organização."));
        return toSilent(run, predictions.findByOrganizationIdAndRunId(org, run.getId()));
    }

    private SilentPrep prepareSilent(UUID cohortId, SilentEvaluationRequest request) {
        ResearchRules.requireSyntheticOnly(patients.countNonSynthetic());
        ResearchCohortEntity cohort = requireCohort(cohortId);
        if (!cohort.isFrozen()) {
            throw DomainException.unprocessable("cohort-not-frozen", "Congele a coorte antes da avaliação silenciosa.");
        }
        String modelKey = request.modelKey() == null || request.modelKey().isBlank()
                ? BreastDummyPredictor.MODEL_ID
                : request.modelKey();
        List<UUID> patientIds = membersOf(cohortId).stream()
                .map(ResearchCohortMemberEntity::getPatientId)
                .toList();
        return new SilentPrep(
                TenantContext.requireOrganizationId(),
                TenantContext.actor(),
                modelKey,
                cohortId,
                patientIds);
    }

    private ResearchResponses.SilentRunResponse persistSilent(
            SilentPrep prep, Map<UUID, BreastDummyPredictor.DummyResult> results) {
        ResearchSilentRunEntity run = ResearchSilentRunEntity.start(
                prep.org(), prep.cohortId(), prep.modelKey(), "pending", prep.actor());
        runs.save(run);
        int abstained = 0;
        String modelVersion = BreastDummyPredictor.MODEL_VERSION;
        for (UUID patientId : prep.patientIds()) {
            BreastDummyPredictor.DummyResult result = results.get(patientId);
            if (result == null) {
                throw new IllegalStateException("Inferência ausente para participante " + patientId);
            }
            modelVersion = result.modelVersion();
            if (result.abstained()) {
                abstained++;
            }
            predictions.save(ResearchSilentPredictionEntity.of(
                    prep.org(),
                    run.getId(),
                    patientId,
                    result.abstained(),
                    result.riskBand(),
                    result.score(),
                    result.abstentionReason()));
        }
        run.record(prep.patientIds().size(), abstained, modelVersion);
        runs.save(run);
        auditService.record(
                prep.org(),
                prep.actor(),
                "RESEARCH_SILENT_EVALUATION_" + run.getStatus(),
                "ResearchSilentRun",
                run.getId(),
                "SUCCESS");
        return toSilent(run, predictions.findByOrganizationIdAndRunId(prep.org(), run.getId()));
    }

    private ResearchProtocolEntity requireProtocol(UUID id) {
        return protocols.findByIdAndOrganizationId(id, TenantContext.requireOrganizationId())
                .orElseThrow(() -> DomainException.notFound("Protocolo de pesquisa não encontrado nesta organização."));
    }

    private ResearchCohortEntity requireCohort(UUID id) {
        return cohorts.findByIdAndOrganizationId(id, TenantContext.requireOrganizationId())
                .orElseThrow(() -> DomainException.notFound("Coorte não encontrada nesta organização."));
    }

    private List<ResearchCohortMemberEntity> membersOf(UUID cohortId) {
        requireCohort(cohortId);
        return members.findByOrganizationIdAndCohortId(TenantContext.requireOrganizationId(), cohortId);
    }

    private static boolean matches(PatientResponse patient, CreateCohortRequest request) {
        if (request.minBirthYear() != null && (patient.birthYear() == null || patient.birthYear() < request.minBirthYear())) {
            return false;
        }
        if (request.maxBirthYear() != null && (patient.birthYear() == null || patient.birthYear() > request.maxBirthYear())) {
            return false;
        }
        return request.sex() == null
                || request.sex().isBlank()
                || request.sex().equalsIgnoreCase(patient.sex());
    }

    private ResearchResponses.ProtocolResponse toProtocol(ResearchProtocolEntity entity) {
        List<ResearchResponses.CohortSummary> summaries = cohorts
                .findByOrganizationIdAndProtocolIdOrderByCreatedAtDesc(entity.getOrganizationId(), entity.getId())
                .stream()
                .map(item -> new ResearchResponses.CohortSummary(
                        item.getId(),
                        item.getStatus(),
                        item.getMemberCount(),
                        item.getMinBirthYear(),
                        item.getMaxBirthYear(),
                        item.getSex(),
                        item.getFrozenAt(),
                        item.isSynthetic()))
                .toList();
        return new ResearchResponses.ProtocolResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getCancerType(),
                entity.getVersionLabel(),
                entity.getInclusionNote(),
                entity.getStatus(),
                entity.isRealData(),
                entity.isSynthetic(),
                ResearchRules.GATE_DISCLAIMER,
                summaries);
    }

    private static ResearchResponses.CohortResponse toCohort(ResearchCohortEntity entity) {
        return new ResearchResponses.CohortResponse(
                entity.getId(),
                entity.getProtocolId(),
                entity.getStatus(),
                entity.getMemberCount(),
                entity.getMinBirthYear(),
                entity.getMaxBirthYear(),
                entity.getSex(),
                entity.getFrozenAt(),
                entity.isSynthetic(),
                ResearchRules.GATE_DISCLAIMER);
    }

    private static ResearchResponses.SilentRunResponse toSilent(
            ResearchSilentRunEntity run, List<ResearchSilentPredictionEntity> items) {
        return new ResearchResponses.SilentRunResponse(
                run.getId(),
                run.getCohortId(),
                run.getModelKey(),
                run.getModelVersion(),
                run.getStatus(),
                run.isVisibleToCare(),
                run.getPredictionCount(),
                run.getAbstainedCount(),
                run.getInterruptionReason(),
                run.isSynthetic(),
                "Resultado invisível à assistência. Não altera fila. Não é diagnóstico. Ensaio sintético.",
                run.getCreatedAt(),
                items.stream()
                        .map(item -> new ResearchResponses.SilentPredictionView(
                                item.getPatientId(),
                                item.isAbstained(),
                                item.getRiskBand(),
                                item.getScore(),
                                item.getAbstentionReason()))
                        .toList());
    }

    private record SilentPrep(UUID org, String actor, String modelKey, UUID cohortId, List<UUID> patientIds) {
    }
}
