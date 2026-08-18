package br.vcsaude.oncoia.core.assessment;

import java.time.Year;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Baseline logístico sintético. Não é modelo clínico. Pesos fixos para o perfil in-process.
 */
public final class BreastLogregPredictor {

    public static final String MODEL_ID = "breast-research-logreg";
    public static final String MODEL_VERSION = "0.1.0-demo";

    private BreastLogregPredictor() {
    }

    public static BreastDummyPredictor.DummyResult predict(Map<String, Object> features) {
        List<String> missing = new ArrayList<>();
        if (features.get("birth_year") == null) {
            missing.add("birth_year");
        }
        if (features.get("sex") == null || features.get("sex").toString().isBlank()) {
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
            return BreastDummyPredictor.DummyResult.abstained(
                    completeness, missing, "INSUFFICIENT_CRITICAL_FIELDS", MODEL_ID, MODEL_VERSION);
        }

        int birthYear = toInt(features.get("birth_year"));
        int age = Year.now().getValue() - birthYear;
        double lump = bool(features.get("breast_lump"));
        double family = bool(features.get("family_history_breast_cancer"));
        double birads = features.get("birads") == null ? 0.0 : toInt(features.get("birads")) / 6.0;
        double days = features.get("days_since_index") == null ? 0.0 : Math.min(1.0, toInt(features.get("days_since_index")) / 90.0);
        double ageNorm = Math.min(1.0, Math.max(0.0, (age - 18) / 72.0));

        double z = -1.8 + 1.1 * ageNorm + 1.4 * lump + 0.9 * family + 1.6 * birads + 0.4 * days;
        double score = 1.0 / (1.0 + Math.exp(-z));
        score = Math.max(0.0, Math.min(1.0, score));
        String band = score >= 0.70 ? "HIGH" : score >= 0.40 ? "INTERMEDIATE" : "LOW";
        boolean ood = age < 18 || age > 100;
        double confidence = Math.max(0.30, completeness - (ood ? 0.20 : 0.0));
        List<Map<String, Object>> factors = new ArrayList<>();
        factors.add(factor("age_group", age >= 50 ? "INCREASES" : "DECREASES", 0.18, age + " anos"));
        if (lump > 0) {
            factors.add(factor("breast_lump", "INCREASES", 0.22, "presente"));
        }
        return BreastDummyPredictor.DummyResult.predicted(
                score,
                days,
                band,
                confidence,
                Math.max(0.0, score - 0.15),
                Math.min(1.0, score + 0.15),
                completeness,
                missing,
                ood,
                factors,
                MODEL_ID,
                MODEL_VERSION);
    }

    private static Map<String, Object> factor(String name, String direction, double importance, String display) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("name", name);
        map.put("direction", direction);
        map.put("importance", importance);
        map.put("displayValue", display);
        return map;
    }

    private static int toInt(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.parseInt(value.toString());
    }

    private static double bool(Object value) {
        if (value instanceof Boolean flag) {
            return flag ? 1.0 : 0.0;
        }
        return value != null && Boolean.parseBoolean(value.toString()) ? 1.0 : 0.0;
    }
}
