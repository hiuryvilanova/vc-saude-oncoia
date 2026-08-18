package br.vcsaude.oncoia.core.assessment;

import java.util.Map;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "oncoia.ml.mode", havingValue = "in-process", matchIfMissing = true)
public class InProcessMlAdapter implements MlInferencePort {

    @Override
    public BreastDummyPredictor.DummyResult infer(Map<String, Object> features, String modelKey) {
        if (BreastLogregPredictor.MODEL_ID.equals(modelKey)) {
            return BreastLogregPredictor.predict(features);
        }
        return BreastDummyPredictor.predict(features);
    }
}
