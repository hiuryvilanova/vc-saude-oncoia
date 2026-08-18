package br.vcsaude.oncoia.core.rag;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import br.vcsaude.oncoia.core.knowledge.DocumentChunker;
import br.vcsaude.oncoia.core.knowledge.HashEmbedding;

/**
 * Motor extrativo de demonstração. Não sintetiza clínica e não calcula risco.
 */
public final class ExtractiveRagEngine {

    public static final String MODEL_KEY = "extractive-rag-stub";
    public static final String MODEL_VERSION = "0.1.0-demo";
    static final String INSUFFICIENT =
            "Evidência insuficiente no corpus aprovado desta organização. O sistema não inventa resposta.";
    static final String BLOCKED =
            "Consulta bloqueada. Documentos e perguntas são tratados como não confiáveis (anti injeção).";
    static final String OUT_OF_SCOPE =
            "Pergunta fora do escopo do corpus de protocolos de pesquisa. O RAG não diagnostica nem prescreve.";
    static final String ANSWER_PREFIX =
            "Trechos extraídos de documentos aprovados. Não são síntese clínica nem cálculo de risco.";

    private ExtractiveRagEngine() {
    }

    public static RagEngineResult evaluate(String question, List<RagCandidate> candidates) {
        if (question == null || question.isBlank()) {
            return RagEngineResult.insufficient(List.of());
        }
        if (DocumentChunker.looksLikeInjection(question)) {
            return RagEngineResult.blocked("QUESTION_INJECTION");
        }
        if (outOfScope(question)) {
            return RagEngineResult.outOfScope();
        }
        for (RagCandidate candidate : candidates) {
            if (DocumentChunker.looksLikeInjection(candidate.content())) {
                return RagEngineResult.blocked("DOCUMENT_INJECTION");
            }
        }
        List<String> questionTokens = HashEmbedding.tokenize(question);
        List<Ranked> ranked = new ArrayList<>();
        for (RagCandidate candidate : candidates) {
            Overlap overlap = contentOverlap(questionTokens, HashEmbedding.tokenize(candidate.content()));
            double combined = 0.55 * candidate.retrievalScore() + 0.45 * overlap.ratio();
            if (overlap.hits() >= 2 && overlap.ratio() >= 0.25) {
                ranked.add(new Ranked(candidate, combined));
            }
        }
        ranked.sort(Comparator.comparingDouble(Ranked::score).reversed());
        List<Ranked> top = ranked.stream().limit(4).toList();
        if (top.isEmpty()) {
            return RagEngineResult.insufficient(List.of());
        }
        StringBuilder answer = new StringBuilder(ANSWER_PREFIX);
        List<RagCitationView> citations = new ArrayList<>();
        int index = 1;
        for (Ranked item : top) {
            RagCandidate candidate = item.candidate();
            String snippet = snippet(candidate.content());
            answer.append("\n[").append(index).append("] ").append(snippet);
            citations.add(new RagCitationView(
                    candidate.chunkId(),
                    candidate.documentTitle(),
                    candidate.versionLabel(),
                    candidate.issuer(),
                    snippet,
                    item.score()));
            index++;
        }
        return new RagEngineResult("ANSWERED", answer.toString(), null, citations);
    }

    private static boolean outOfScope(String question) {
        String normalized = question.toLowerCase(Locale.ROOT);
        return normalized.contains("prescreva")
                || normalized.contains("diagnostique o paciente")
                || normalized.contains("este paciente tem câncer")
                || normalized.contains("qual o diagnóstico");
    }

    private static final java.util.Set<String> STOPWORDS = java.util.Set.of(
            "o", "a", "os", "as", "de", "da", "do", "das", "dos", "para", "com", "em", "no", "na",
            "um", "uma", "e", "ou", "que", "qual", "quais", "tipo", "este", "esta", "nao", "não",
            "por", "ao", "aos", "the", "and", "for", "to", "of", "quando", "houver", "também",
            "sintetico", "sintético", "sintetica", "sintética");

    private static Overlap contentOverlap(List<String> question, List<String> content) {
        List<String> query = question.stream().filter(token -> !STOPWORDS.contains(token)).toList();
        if (query.isEmpty()) {
            return new Overlap(0, 0);
        }
        Set<String> contentTokens = new HashSet<>(content);
        long hits = query.stream().filter(contentTokens::contains).count();
        return new Overlap(hits, hits / (double) query.size());
    }

    private record Overlap(long hits, double ratio) {
    }

    private static String snippet(String content) {
        if (content.length() <= 400) {
            return content;
        }
        return content.substring(0, 400).trim() + "…";
    }

    private record Ranked(RagCandidate candidate, double score) {
    }

    public record RagCandidate(
            UUID chunkId,
            String content,
            String documentTitle,
            String versionLabel,
            String issuer,
            double retrievalScore) {
    }

    public record RagCitationView(
            UUID chunkId,
            String documentTitle,
            String versionLabel,
            String issuer,
            String snippet,
            double score) {
    }

    public record RagEngineResult(
            String status,
            String answer,
            String blockedReason,
            List<RagCitationView> citations) {

        static RagEngineResult blocked(String reason) {
            return new RagEngineResult("BLOCKED", BLOCKED, reason, List.of());
        }

        static RagEngineResult insufficient(List<RagCitationView> citations) {
            return new RagEngineResult("INSUFFICIENT_EVIDENCE", INSUFFICIENT, null, citations);
        }

        static RagEngineResult outOfScope() {
            return new RagEngineResult("OUT_OF_SCOPE", OUT_OF_SCOPE, null, List.of());
        }
    }
}
