package br.vcsaude.oncoia.core.policy;

public final class PrioritizationPolicyEngine {

    private PrioritizationPolicyEngine() {
    }

    public static String suggest(
            boolean abstained, boolean outOfDistribution, double completeness, Double score, Double delayRisk) {
        if (abstained) {
            return "MANUAL_REVIEW";
        }
        if (outOfDistribution || completeness < 0.50) {
            return "MANUAL_REVIEW";
        }
        double resolvedScore = score == null ? 0 : score;
        double delay = delayRisk == null ? 0 : delayRisk;
        if (resolvedScore >= 0.70 || delay >= 0.60) {
            return "HIGH";
        }
        if (resolvedScore >= 0.40) {
            return "MANUAL_REVIEW";
        }
        return "ROUTINE";
    }
}
