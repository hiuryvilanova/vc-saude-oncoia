package br.vcsaude.oncoia.core.assessment;

import java.util.Map;

public interface MlInferencePort {

    BreastDummyPredictor.DummyResult infer(Map<String, Object> features, String modelKey);

    default BreastDummyPredictor.DummyResult infer(Map<String, Object> features) {
        return infer(features, BreastDummyPredictor.MODEL_ID);
    }
}
