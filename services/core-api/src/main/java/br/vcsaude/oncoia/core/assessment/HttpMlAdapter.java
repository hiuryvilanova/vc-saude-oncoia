package br.vcsaude.oncoia.core.assessment;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
@ConditionalOnProperty(name = "oncoia.ml.mode", havingValue = "http")
public class HttpMlAdapter implements MlInferencePort {

    private final HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final URI predictionsUri;

    public HttpMlAdapter(@Value("${oncoia.ml.base-url}") String baseUrl) {
        String normalized = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.predictionsUri = URI.create(normalized + "/v1/predictions");
    }

    @Override
    @SuppressWarnings("unchecked")
    public BreastDummyPredictor.DummyResult infer(Map<String, Object> features, String modelKey) {
        String requested = modelKey == null || modelKey.isBlank() ? BreastDummyPredictor.MODEL_ID : modelKey;
        try {
            String payload = objectMapper.writeValueAsString(
                    Map.of("cancerType", "BREAST", "features", features, "synthetic", true, "modelKey", requested));
            HttpRequest request = HttpRequest.newBuilder(predictionsUri)
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400 || response.body() == null || response.body().isBlank()) {
                throw new IllegalStateException("ML service HTTP " + response.statusCode() + ": " + response.body());
            }
            Map<String, Object> body = objectMapper.readValue(response.body(), new TypeReference<Map<String, Object>>() {
            });
            boolean abstained = Boolean.TRUE.equals(body.get("abstained"));
            List<String> missing = (List<String>) body.getOrDefault("criticalFieldsMissing", List.of());
            List<Map<String, Object>> factors = (List<Map<String, Object>>) body.getOrDefault("factors", List.of());
            String modelId = body.get("modelId") == null ? requested : String.valueOf(body.get("modelId"));
            String modelVersion = body.get("modelVersion") == null
                    ? BreastDummyPredictor.MODEL_VERSION
                    : String.valueOf(body.get("modelVersion"));
            return new BreastDummyPredictor.DummyResult(
                    abstained,
                    (String) body.get("abstentionReason"),
                    toDouble(body.get("score")),
                    toDouble(body.get("delayRiskScore")),
                    (String) body.getOrDefault("riskBand", "UNKNOWN"),
                    toDouble(body.get("confidence")),
                    toDouble(body.get("uncertaintyLower")),
                    toDouble(body.get("uncertaintyUpper")),
                    body.get("completeness") == null ? 0.0 : toDouble(body.get("completeness")),
                    missing,
                    Boolean.TRUE.equals(body.get("outOfDistribution")),
                    factors,
                    modelId,
                    modelVersion);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Chamada ao serviço de ML demonstrativo interrompida.", ex);
        } catch (Exception ex) {
            throw new IllegalStateException("Falha ao chamar o serviço de ML demonstrativo.", ex);
        }
    }

    private static Double toDouble(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        return Double.parseDouble(value.toString());
    }
}
