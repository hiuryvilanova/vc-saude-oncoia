package br.vcsaude.oncoia.core.research;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ResearchResponses {

    private ResearchResponses() {
    }

    public record GateResponse(
            boolean realDataAllowed,
            boolean silentCareFlowAllowed,
            boolean syntheticRehearsalAllowed,
            List<String> blockers,
            String disclaimer) {
    }

    public record ProtocolResponse(
            UUID id,
            String title,
            String cancerType,
            String versionLabel,
            String inclusionNote,
            String status,
            boolean realData,
            boolean synthetic,
            String disclaimer,
            List<CohortSummary> cohorts) {
    }

    public record CohortSummary(
            UUID id,
            String status,
            int memberCount,
            Integer minBirthYear,
            Integer maxBirthYear,
            String sex,
            Instant frozenAt,
            boolean synthetic) {
    }

    public record CohortResponse(
            UUID id,
            UUID protocolId,
            String status,
            int memberCount,
            Integer minBirthYear,
            Integer maxBirthYear,
            String sex,
            Instant frozenAt,
            boolean synthetic,
            String disclaimer) {
    }

    public record QualityResponse(
            UUID cohortId,
            int members,
            int missingBirthYear,
            int missingSex,
            double completeness,
            boolean syntheticOnly,
            String disclaimer) {
    }

    public record SplitArm(String name, int members, int missingBirthYear, int missingSex) {
    }

    public record TemporalResponse(
            UUID cohortId,
            Integer medianBirthYear,
            List<SplitArm> arms,
            String disclaimer) {
    }

    public record ExternalResponse(
            UUID cohortId,
            List<SplitArm> sites,
            String disclaimer) {
    }

    public record EquityResponse(
            UUID cohortId,
            Map<String, Long> bySex,
            Map<String, Long> byAgeBand,
            String disclaimer) {
    }

    public record SilentRunResponse(
            UUID id,
            UUID cohortId,
            String modelKey,
            String modelVersion,
            String status,
            boolean visibleToCare,
            int predictionCount,
            int abstainedCount,
            String interruptionReason,
            boolean synthetic,
            String disclaimer,
            Instant createdAt,
            List<SilentPredictionView> predictions) {
    }

    public record SilentPredictionView(
            UUID patientId,
            boolean abstained,
            String riskBand,
            BigDecimal score,
            String abstentionReason) {
    }
}
