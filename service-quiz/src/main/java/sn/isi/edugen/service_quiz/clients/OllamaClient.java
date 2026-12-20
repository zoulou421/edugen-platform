package sn.isi.edugen.service_quiz.clients;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;

/**
 * Client HTTP dédié à l'invocation du modèle de langage local Ollama
 * avec sortie forcée au format JSON et timeout étendu.
 */
@Component
public class OllamaClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String model;

    public OllamaClient(
            @Value("${edugen.ollama.url}") String ollamaUrl,
            @Value("${edugen.ollama.model}") String model,
            ObjectMapper objectMapper) {

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofMinutes(5));

        this.restClient = RestClient.builder()
                .baseUrl(ollamaUrl)
                .requestFactory(requestFactory)
                .build();
        this.objectMapper = objectMapper;
        this.model = model;
    }

    /**
     * Envoie un prompt à Ollama (/api/generate) et retourne le texte JSON brut généré.
     */
    public String genererJson(String prompt) {
        Map<String, Object> body = Map.of(
                "model", model,
                "prompt", prompt,
                "stream", false,
                "format", "json"
        );

        String rawBody = restClient.post()
                .uri("/api/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);

        if (rawBody == null || rawBody.isBlank()) {
            return "{}";
        }

        try {
            JsonNode node = objectMapper.readTree(rawBody);
            return node.has("response") ? node.get("response").asText() : "{}";
        } catch (Exception e) {
            return "{}";
        }
    }
}