package br.vcsaude.oncoia.core.rag;

import java.util.List;

public interface RagQueryPort {

    ExtractiveRagEngine.RagEngineResult evaluate(String question, List<ExtractiveRagEngine.RagCandidate> candidates);
}
