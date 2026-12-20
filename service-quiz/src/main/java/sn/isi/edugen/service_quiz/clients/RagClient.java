package sn.isi.edugen.service_quiz.clients;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * Client HTTP dédié à la recherche sémantique de fragments pédagogiques
 * auprès du microservice service-rag (CQ4).
 */
@Component
public class RagClient {

    private static final Logger log = LoggerFactory.getLogger(RagClient.class);

    private final RestClient restClient;

    public RagClient(@Value("${edugen.rag.url}") String ragUrl) {
        this.restClient = RestClient.create(ragUrl);
    }

    /**
     * Interroge l'endpoint /search de service-rag pour récupérer les extraits les plus pertinents.
     *
     * @param matiereId Identifiant de la matière concernée
     * @param query     Thème ou requête de recherche
     * @param topK      Nombre maximal de fragments à retourner
     * @return Liste des fragments retournés (liste vide en cas d'erreur ou d'absence de résultats)
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> rechercherFragments(Long matiereId, String query, int topK) {
        try {
            Map<String, Object> body = Map.of(
                    "query", query,
                    "matiere_id", matiereId,
                    "top_k", topK
            );

            Map<String, Object> response = restClient.post()
                    .uri("/search")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            if (response != null && response.get("results") instanceof List<?> list) {
                return (List<Map<String, Object>>) list;
            }
        } catch (Exception e) {
            log.error("Erreur lors de l'appel à service-rag", e);
        }
        return List.of();
    }
}