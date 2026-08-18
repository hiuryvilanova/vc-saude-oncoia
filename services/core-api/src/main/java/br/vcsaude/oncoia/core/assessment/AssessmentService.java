package br.vcsaude.oncoia.core.assessment;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.vcsaude.oncoia.core.audit.AuditService;
import br.vcsaude.oncoia.core.outbox.OutboxService;
import br.vcsaude.oncoia.core.patient.PatientEntity;
import br.vcsaude.oncoia.core.patient.PatientService;
import br.vcsaude.oncoia.core.policy.PrioritizationPolicyEngine;
import br.vcsaude.oncoia.core.queue.QueueService;
import br.vcsaude.oncoia.core.review.ReviewRules;
import br.vcsaude.oncoia.core.shared.domain.DomainException;
import br.vcsaude.oncoia.core.shared.security.TenantContext;
import br.vcsaude.oncoia.core.timeline.ClinicalSnapshot;
import br.vcsaude.oncoia.core.timeline.TimelineService;

@Service
public class AssessmentService {

    private final PatientService patientService;
    private final TimelineService timelineService;
    private final RiskAssessmentRepository assessments;
    private final MlInferencePort ml;
    private final QueueService queueService;
    private final AuditService auditService;
    private final OutboxService outboxService;

    public AssessmentService(
            PatientService patientService,
            TimelineService timelineService,
            RiskAssessmentRepository assessments,
            MlInferencePort ml,
            QueueService queueService,
            AuditService auditService,
            OutboxService outboxService) {
        this.patientService = patientService;
        this.timelineService = timelineService;
        this.assessments = assessments;
        this.ml = ml;
        this.queueService = queueService;
        this.auditService = auditService;
        this.outboxService = outboxService;
    }

    @Transactional
    @PreAuthorize("hasAnyRole('CLINICAL_REVIEWER','SYSTEM_ADMIN')")
    public AssessmentResponse request(UUID patientId, String modelKey) {
        UUID org = TenantContext.requireOrganizationId();
        PatientEntity patient = patientService.require(patientId);
        Map<String, Object> features = snapshotFeatures(patient);
        String requested = modelKey == null || modelKey.isBlank()
                ? BreastDummyPredictor.MODEL_ID
                : modelKey;
        if (!BreastDummyPredictor.MODEL_ID.equals(requested) && !BreastLogregPredictor.MODEL_ID.equals(requested)) {
            throw DomainException.badRequest("unknown-model", "Modelo demonstrativo desconhecido.");
        }
        RiskAssessmentEntity assessment = RiskAssessmentEntity.start(org, patientId, TenantContext.actor());
        BreastDummyPredictor.DummyResult result = ml.infer(features, requested);
        String priority = PrioritizationPolicyEngine.suggest(
                result.abstained(),
                result.outOfDistribution(),
                result.completeness(),
                result.score(),
                result.delayRiskScore());
        FeatureSnapshotEntity snapshot = FeatureSnapshotEntity.of(assessment, features, result.criticalFieldsMissing());
        PredictionEntity prediction = PredictionEntity.of(assessment, result);
        assessment.apply(result, priority, snapshot, prediction);
        assessments.save(assessment);
        timelineService.append(
                patientId,
                "RISK_ASSESSMENT",
                LocalDate.now(),
                "Avaliação demonstrativa " + assessment.getStatus(),
                "modelo " + assessment.getModelVersion(),
                assessment.getId());
        auditService.record(org, TenantContext.actor(), "RISK_ASSESSMENT_REQUESTED", "RiskAssessment", assessment.getId(),
                "SUCCESS");
        outboxService.publish(result.abstained() ? "PredictionAbstained" : "PredictionGenerated", assessment.getId(),
                Map.of("synthetic", true, "modelVersion", result.modelVersion()));
        outboxService.publish("PrioritizationSuggested", assessment.getId(), Map.of("priority", priority));
        return AssessmentResponse.from(assessment);
    }

    public BreastDummyPredictor.DummyResult inferPreview(UUID patientId, String modelKey) {
        return inferPreviews(List.of(patientId), modelKey).get(patientId);
    }

    public Map<UUID, BreastDummyPredictor.DummyResult> inferPreviews(List<UUID> patientIds, String modelKey) {
        if (patientIds == null || patientIds.isEmpty()) {
            return Map.of();
        }
        String requested = modelKey == null || modelKey.isBlank()
                ? BreastDummyPredictor.MODEL_ID
                : modelKey;
        if (!BreastDummyPredictor.MODEL_ID.equals(requested) && !BreastLogregPredictor.MODEL_ID.equals(requested)) {
            throw DomainException.badRequest("unknown-model", "Modelo demonstrativo desconhecido.");
        }
        List<PatientEntity> loaded = patientService.requireAll(patientIds);
        Map<UUID, PatientEntity> byId = new LinkedHashMap<>();
        for (PatientEntity patient : loaded) {
            byId.put(patient.getId(), patient);
        }
        Map<UUID, ClinicalSnapshot> snapshots = timelineService.clinicalSnapshots(patientIds);
        List<FeatureJob> jobs = new ArrayList<>();
        for (UUID patientId : patientIds) {
            PatientEntity patient = byId.get(patientId);
            if (patient == null) {
                throw DomainException.notFound("Participante não encontrado nesta organização.");
            }
            jobs.add(new FeatureJob(patientId, featuresFrom(patient, snapshots.get(patientId))));
        }
        Map<UUID, BreastDummyPredictor.DummyResult> results = new LinkedHashMap<>();
        if (jobs.size() == 1) {
            FeatureJob job = jobs.getFirst();
            results.put(job.patientId(), ml.infer(job.features(), requested));
            return results;
        }
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<FeatureResult>> futures = jobs.stream()
                    .map(job -> executor.submit(() -> new FeatureResult(job.patientId(), ml.infer(job.features(), requested))))
                    .toList();
            for (Future<FeatureResult> future : futures) {
                FeatureResult inferred = future.get();
                results.put(inferred.patientId(), inferred.result());
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Inferência silenciosa interrompida.", ex);
        } catch (ExecutionException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof RuntimeException runtime) {
                throw runtime;
            }
            throw new IllegalStateException("Falha na inferência silenciosa.", cause);
        }
        return results;
    }

    @Transactional(readOnly = true)
    public long countPendingReview() {
        return assessments.countByOrganizationIdAndStatusIn(
                TenantContext.requireOrganizationId(),
                List.of("POLICY_APPLIED", "ABSTAINED"));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('CLINICAL_REVIEWER','REGULATION_ANALYST','AUDITOR','RESEARCHER','SYSTEM_ADMIN')")
    public AssessmentResponse get(UUID id) {
        return AssessmentResponse.from(require(id));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('CLINICAL_REVIEWER','REGULATION_ANALYST','AUDITOR','RESEARCHER','SYSTEM_ADMIN')")
    public List<AssessmentResponse> list(UUID patientId) {
        UUID org = TenantContext.requireOrganizationId();
        patientService.require(patientId);
        return assessments.findByOrganizationIdAndPatientIdOrderByCreatedAtDesc(org, patientId).stream()
                .map(AssessmentResponse::from)
                .toList();
    }

    @Transactional
    @PreAuthorize("hasRole('CLINICAL_REVIEWER') or hasRole('SYSTEM_ADMIN')")
    public AssessmentResponse review(UUID assessmentId, ReviewRequest request) {
        ReviewRules.requireJustificationForOverride(request.decision(), request.justification());
        RiskAssessmentEntity assessment = require(assessmentId);
        String finalPriority = ReviewRules.resolveFinalPriority(
                request.decision(), assessment.getSuggestedPriority(), request.finalPriority());
        HumanReviewEntity review = HumanReviewEntity.of(assessment, request.decision(), request.justification(),
                finalPriority, TenantContext.actor());
        assessment.getReviews().add(review);
        assessment.reviewed(finalPriority, TenantContext.actor());
        UUID org = assessment.getOrganizationId();
        queueService.enterFromReview(
                assessment.getId(),
                assessment.getPatientId(),
                "BREAST",
                assessment.getSuggestedPriority(),
                finalPriority,
                request.justification());
        timelineService.append(
                assessment.getPatientId(),
                "HUMAN_REVIEW",
                LocalDate.now(),
                "Revisão humana: " + request.decision(),
                "prioridade final " + finalPriority,
                assessment.getId());
        auditService.record(org, TenantContext.actor(), "HUMAN_REVIEW_COMPLETED", "RiskAssessment", assessment.getId(),
                "SUCCESS");
        outboxService.publish("HumanReviewCompleted", assessment.getId(), Map.of("decision", request.decision()));
        outboxService.publish("QueuePriorityChanged", assessment.getId(), Map.of("finalPriority", finalPriority));
        assessments.save(assessment);
        return AssessmentResponse.from(assessment);
    }

    RiskAssessmentEntity require(UUID id) {
        return assessments.findByIdAndOrganizationId(id, TenantContext.requireOrganizationId())
                .orElseThrow(() -> DomainException.notFound("Avaliação não encontrada nesta organização."));
    }

    private Map<String, Object> snapshotFeatures(PatientEntity patient) {
        return featuresFrom(patient, timelineService.clinicalSnapshot(patient.getId()));
    }

    private static Map<String, Object> featuresFrom(PatientEntity patient, ClinicalSnapshot clinical) {
        ClinicalSnapshot snapshot = clinical == null
                ? new ClinicalSnapshot(false, false, null, null)
                : clinical;
        Map<String, Object> features = new LinkedHashMap<>();
        features.put("birth_year", patient.getBirthYear());
        features.put("sex", patient.getSex());
        features.put("breast_lump", snapshot.breastLump() ? Boolean.TRUE : null);
        features.put("family_history_breast_cancer", snapshot.familyHistoryBreast() ? Boolean.TRUE : null);
        features.put("birads", snapshot.birads());
        features.put(
                "days_since_index",
                snapshot.indexDate() == null ? null : (int) ChronoUnit.DAYS.between(snapshot.indexDate(), LocalDate.now()));
        return features;
    }

    private record FeatureJob(UUID patientId, Map<String, Object> features) {
    }

    private record FeatureResult(UUID patientId, BreastDummyPredictor.DummyResult result) {
    }
}
