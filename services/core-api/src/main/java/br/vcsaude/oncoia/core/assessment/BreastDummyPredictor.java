package br.vcsaude.oncoia.core.assessment;

import java.time.Year;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Heurística determinística de demonstração. Não é modelo clínico.
 */
public final class BreastDummyPredictor {

    public static final String MODEL_ID = "breast-research-dummy";
    public static final String MODEL_VERSION = "0.1.0-demo";
    public static final String FEATURE_SCHEMA = "1.0.0";

    private BreastDummyPredictor() {
    }

    public static DummyResult predict(Map<String, Object> features) {
        List<String> missing = new ArrayList<>();
        if (features.get("birth_year") == null) {
            missing.add("birth_year");
        }
        if (isBlank(features.get("sex"))) {
            missing.add("sex");
        }
        int present = 0;
        String[] tracked = {"birth_year", "sex", "breast_lump", "family_history_breast_cancer", "birads", "days_since_index"};
        for (String field : tracked) {
            if (features.get(field) != null) {
                present++;
            }
        }
        double completeness = present / (double) tracked.length;

        if (!missing.isEmpty()) {
            return DummyResult.abstained(completeness, missing, "INSUFFICIENT_CRITICAL_FIELDS");
        }

        int birthYear = toInt(features.get("birth_year"));
        int age = Year.now().getValue() - birthYear;
        boolean lump = toBoolean(features.get("breast_lump"));
        boolean family = toBoolean(features.get("family_history_breast_cancer"));
        Integer birads = features.get("birads") == null ? null : toInt(features.get("birads"));
        Integer days = features.get("days_since_index") == null ? null : toInt(features.get("days_since_index"));

        double score = 0.10;
        if (age >= 50) {
            score += 0.15;
        }
        if (age >= 70) {
            score += 0.10;
        }
        if (lump) {
            score += 0.25;
        }
        if (family) {
            score += 0.15;
        }
        if (birads != null && birads >= 4) {
            score += 0.30;
        }
        if (birads != null && birads >= 5) {
            score += 0.15;
        }
        score = Math.max(0.0, Math.min(1.0, score));

        double delay = 0.15;
        if (days != null && days > 60) {
            delay = 0.70;
        } else if (days != null && days > 30) {
            delay = 0.40;
        }

        boolean ood = age < 18 || age > 100 || (birads != null && (birads < 0 || birads > 6));
        String band = score >= 0.70 ? "HIGH" : score >= 0.40 ? "INTERMEDIATE" : "LOW";
        double confidence = Math.max(0.35, completeness - (ood ? 0.20 : 0.0));
        double lower = Math.max(0.0, score - 0.12);
        double upper = Math.min(1.0, score + 0.12);

        List<Map<String, Object>> factors = new ArrayList<>();
        factors.add(factor("age_group", age >= 50 ? "INCREASES" : "DECREASES", age >= 50 ? 0.21 : 0.05, age + " anos"));
        if (lump) {
            factors.add(factor("breast_lump", "INCREASES", 0.25, "presente"));
        }
        if (family) {
            factors.add(factor("family_history_breast_cancer", "INCREASES", 0.15, "presente"));
        }
        if (birads != null) {
            factors.add(factor("birads", birads >= 4 ? "INCREASES" : "NEUTRAL", birads >= 4 ? 0.30 : 0.04, String.valueOf(birads)));
        }

        return DummyResult.predicted(score, delay, band, confidence, lower, upper, completeness, missing, ood, factors);
    }

    private static Map<String, Object> factor(String name, String direction, double importance, String display) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("name", name);
        map.put("direction", direction);
        map.put("importance", importance);
        map.put("displayValue", display);
        return map;
    }

    private static boolean isBlank(Object value) {
        return value == null || value.toString().isBlank();
    }

    private static int toInt(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.parseInt(value.toString());
    }

    private static boolean toBoolean(Object value) {
        if (value instanceof Boolean bool) {
            return bool;
        }
        return value != null && Boolean.parseBoolean(value.toString());
    }

    public record DummyResult(
            boolean abstained,
            String abstentionReason,
            Double score,
            Double delayRiskScore,
            String riskBand,
            Double confidence,
            Double uncertaintyLower,
            Double uncertaintyUpper,
            double completeness,
            List<String> criticalFieldsMissing,
            boolean outOfDistribution,
            List<Map<String, Object>> factors,
            String modelId,
            String modelVersion) {

        static DummyResult abstained(double completeness, List<String> missing, String reason) {
            return abstained(completeness, missing, reason, MODEL_ID, MODEL_VERSION);
        }

        public static DummyResult abstained(
                double completeness, List<String> missing, String reason, String modelId, String modelVersion) {
            return new DummyResult(
                    true, reason, null, null, "UNKNOWN", null, null, null, completeness, missing, false, List.of(),
                    modelId, modelVersion);
        }

        static DummyResult predicted(
                double score,
                double delay,
                String band,
                double confidence,
                double lower,
                double upper,
                double completeness,
                List<String> missing,
                boolean ood,
                List<Map<String, Object>> factors) {
            return predicted(
                    score, delay, band, confidence, lower, upper, completeness, missing, ood, factors, MODEL_ID, MODEL_VERSION);
        }

        public static DummyResult predicted(
                double score,
                double delay,
                String band,
                double confidence,
                double lower,
                double upper,
                double completeness,
                List<String> missing,
                boolean ood,
                List<Map<String, Object>> factors,
                String modelId,
                String modelVersion) {
            return new DummyResult(
                    false, null, score, delay, band, confidence, lower, upper, completeness, missing, ood, factors,
                    modelId, modelVersion);
        }
    }
}
