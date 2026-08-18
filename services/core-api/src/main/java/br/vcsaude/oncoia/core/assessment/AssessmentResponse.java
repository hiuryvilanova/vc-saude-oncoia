package br.vcsaude.oncoia.core.assessment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AssessmentResponse(
        UUID id,
        UUID patientId,
        String cancerType,
        String status,
        String modelId,
        String modelVersion,
        String policyVersion,
        boolean synthetic,
        BigDecimal completeness,
        List<String> criticalFieldsMissing,
        String abstentionReason,
        String suggestedPriority,
        String finalPriority,
        PredictionView prediction,
        List<FactorView> factors,
        String clinicalDisclaimer,
        String demoDisclaimer,
        Instant createdAt) {

    public static AssessmentResponse from(RiskAssessmentEntity entity) {
        FeatureSnapshotEntity snapshot = entity.getSnapshot();
        PredictionEntity prediction = entity.getPrediction();
        List<FactorView> factors = prediction == null ? List.of() : prediction.getFactors().stream()
                .map(item -> new FactorView(item.getName(), item.getDirection(), item.getImportance(), item.getDisplayValue()))
                .toList();
        PredictionView view = prediction == null ? null : new PredictionView(
                prediction.getScore(),
                prediction.getDelayRiskScore(),
                prediction.getRiskBand(),
                prediction.getConfidence(),
                prediction.getUncertaintyLower(),
                prediction.getUncertaintyUpper(),
                prediction.isOutOfDistribution());
        return new AssessmentResponse(
                entity.getId(),
                entity.getPatientId(),
                entity.getCancerType(),
                entity.getStatus(),
                entity.getModelKey(),
                entity.getModelVersion(),
                entity.getPolicyVersion(),
                entity.isSynthetic(),
                entity.getCompleteness(),
                snapshot == null || snapshot.getCriticalFieldsMissing() == null
                        ? List.of()
                        : snapshot.getCriticalFieldsMissing(),
                entity.getAbstentionReason(),
                entity.getSuggestedPriority(),
                entity.getFinalPriority(),
                view,
                factors,
                "Ambiente de pesquisa e apoio à decisão. Este resultado não representa diagnóstico e exige revisão profissional.",
                "Modelo demonstrativo executado com dados sintéticos. Nenhuma conclusão clínica pode ser obtida a partir deste resultado.",
                entity.getCreatedAt());
    }

    public record PredictionView(
            BigDecimal score,
            BigDecimal delayRiskScore,
            String riskBand,
            BigDecimal confidence,
            BigDecimal uncertaintyLower,
            BigDecimal uncertaintyUpper,
            boolean outOfDistribution) {
    }

    public record FactorView(String name, String direction, BigDecimal importance, String displayValue) {
    }
}
