package br.vcsaude.oncoia.core.assessment;

import java.util.Map;

import org.junit.jupiter.api.Test;

import br.vcsaude.oncoia.core.policy.PrioritizationPolicyEngine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BreastDummyPredictorTest {

    @Test
    void abstainsWhenCriticalFieldsMissing() {
        var result = BreastDummyPredictor.predict(Map.of());
        assertTrue(result.abstained());
        assertEquals("INSUFFICIENT_CRITICAL_FIELDS", result.abstentionReason());
        assertTrue(result.criticalFieldsMissing().contains("birth_year"));
        assertNull(result.score());
    }

    @Test
    void isDeterministicForSameFeatures() {
        Map<String, Object> features = Map.of(
                "birth_year", 1968,
                "sex", "FEMALE",
                "breast_lump", true,
                "family_history_breast_cancer", true,
                "birads", 4,
                "days_since_index", 10);
        var first = BreastDummyPredictor.predict(features);
        var second = BreastDummyPredictor.predict(features);
        assertEquals(first.score(), second.score());
        assertEquals("HIGH", suggest(first));
    }

    @Test
    void policySendsAbstentionToManualReview() {
        var result = BreastDummyPredictor.predict(Map.of("sex", "FEMALE"));
        assertEquals("MANUAL_REVIEW", suggest(result));
    }

    private static String suggest(BreastDummyPredictor.DummyResult result) {
        return PrioritizationPolicyEngine.suggest(
                result.abstained(),
                result.outOfDistribution(),
                result.completeness(),
                result.score(),
                result.delayRiskScore());
    }
}
