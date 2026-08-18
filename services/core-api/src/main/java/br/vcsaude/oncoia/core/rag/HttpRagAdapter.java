package br.vcsaude.oncoia.core.rag;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
@ConditionalOnProperty(name = "oncoia.rag.mode", havingValue = "http")
public class HttpRagAdapter implements RagQueryPort {

    private final HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final URI queryUri;

    public HttpRagAdapter(@Value("${oncoia.rag.base-url}") String baseUrl) {
        String normalized = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.queryUri = URI.create(normalized + "/v1/query");
    }

    @Override
    public ExtractiveRagEngine.RagEngineResult evaluate(
            String question, List<ExtractiveRagEngine.RagCandidate> candidates) {
        try {
            List<Map<String, Object>> payloadCandidates = new ArrayList<>();
            for (ExtractiveRagEngine.RagCandidate candidate : candidates) {
                payloadCandidates.add(Map.of(
                        "id", candidate.chunkId().toString(),
                        "content", candidate.content(),
                        "documentTitle", candidate.documentTitle(),
                        "versionLabel", candidate.versionLabel(),
                        "issuer", candidate.issuer(),
                        "score", candidate.retrievalScore()));
            }
            String payload = objectMapper.writeValueAsString(Map.of(
                    "question", question,
                    "candidates", payloadCandidates,
                    "synthetic", true));
            HttpRequest request = HttpRequest.newBuilder(queryUri)
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400 || response.body() == null || response.body().isBlank()) {
                throw new IllegalStateException("RAG service HTTP " + response.statusCode() + ": " + response.body());
            }
            Map<String, Object> body = objectMapper.readValue(response.body(), new TypeReference<Map<String, Object>>() {
            });
            List<ExtractiveRagEngine.RagCitationView> citations = new ArrayList<>();
            Object rawCitations = body.get("citations");
            if (rawCitations instanceof List<?> list) {
                for (Object item : list) {
                    if (item instanceof Map<?, ?> map) {
                        citations.add(new ExtractiveRagEngine.RagCitationView(
                                UUID.fromString(String.valueOf(map.get("chunkId"))),
                                String.valueOf(map.get("documentTitle")),
                                String.valueOf(map.get("versionLabel")),
                                String.valueOf(map.get("issuer")),
                                String.valueOf(map.get("snippet")),
                                toDouble(map.get("score"))));
                    }
                }
            }
            return new ExtractiveRagEngine.RagEngineResult(
                    String.valueOf(body.getOrDefault("status", "INSUFFICIENT_EVIDENCE")),
                    String.valueOf(body.getOrDefault("answer", ExtractiveRagEngine.INSUFFICIENT)),
                    body.get("blockedReason") == null ? null : String.valueOf(body.get("blockedReason")),
                    citations);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Chamada ao serviço de RAG demonstrativo interrompida.", ex);
        } catch (Exception ex) {
            throw new IllegalStateException("Falha ao chamar o serviço de RAG demonstrativo.", ex);
        }
    }

    private static double toDouble(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        return value == null ? 0.0 : Double.parseDouble(value.toString());
    }
}
