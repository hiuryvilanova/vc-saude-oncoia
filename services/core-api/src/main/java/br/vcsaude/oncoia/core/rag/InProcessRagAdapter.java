package br.vcsaude.oncoia.core.rag;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "oncoia.rag.mode", havingValue = "in-process", matchIfMissing = true)
public class InProcessRagAdapter implements RagQueryPort {

    @Override
    public ExtractiveRagEngine.RagEngineResult evaluate(
            String question, List<ExtractiveRagEngine.RagCandidate> candidates) {
        return ExtractiveRagEngine.evaluate(question, candidates);
    }
}
