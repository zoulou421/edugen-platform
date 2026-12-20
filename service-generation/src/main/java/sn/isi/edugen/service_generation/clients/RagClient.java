package sn.isi.edugen.service_generation.clients;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import sn.isi.edugen.service_generation.dtos.RagFragmentDto;
import sn.isi.edugen.service_generation.dtos.RagSearchRequestDto;
import sn.isi.edugen.service_generation.exceptions.RagServiceException;

import java.util.Collections;
import java.util.List;

/**
 * Client HTTP chargé de communiquer avec le microservice de recherche documentaire
 * {@code service-rag} (Python / pgvector).
 */
@Component
public class RagClient {

    private static final Logger log = LoggerFactory.getLogger(RagClient.class);

    private final RestClient restClient;
    private final String ragBaseUrl;

    /**
     * Initialise le client REST avec l'URL définie dans {@code application.yaml}
     * ({@code edugen.rag.base-url: http://127.0.0.1:8084}).
     *
     * @param ragBaseUrl URL de base du microservice {@code service-rag}
     */
    public RagClient(@Value("${edugen.rag.base-url}") String ragBaseUrl) {
        this.ragBaseUrl = ragBaseUrl;
        this.restClient = RestClient.builder()
                .baseUrl(ragBaseUrl)
                .build();
    }

    /**
     * Interroge {@code service-rag} ({@code POST /search}) pour récupérer les fragments pertinents.
     *
     * @param request paramètres de recherche (sérialisés en query, top_k, threshold, ressource_id)
     * @return la liste des fragments pertinents trouvés (vide si aucun ne dépasse le seuil)
     * @throws RagServiceException si la communication avec {@code service-rag} échoue
     */
    public List<RagFragmentDto> rechercherFragments(RagSearchRequestDto request) {
        try {
            log.info("Appel à service-rag ({}/search) pour l'utilisateur {}",
                    ragBaseUrl, request.getUtilisateurId());

            RagSearchEnvelope response = restClient.post()
                    .uri("/search")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(RagSearchEnvelope.class);

            if (response == null || response.getResults() == null) {
                return Collections.emptyList();
            }

            log.info("Réponse service-rag : {} fragment(s) trouvé(s)", response.getResults().size());
            return response.getResults();

        } catch (Exception ex) {
            log.error("Échec de la communication avec service-rag ({}) : {}", ragBaseUrl, ex.getMessage());
            throw new RagServiceException(
                    "Impossible de contacter le service de recherche documentaire (service-rag).",
                    ex
            );
        }
    }

    /**
     * Enveloppe interne correspondant à la réponse JSON de {@code POST /search}
     * dans {@code app/main.py} ({@code {"statut": ..., "results": [...]}}).
     */
    private static class RagSearchEnvelope {

        private List<RagFragmentDto> results;

        public List<RagFragmentDto> getResults() {
            return results;
        }

        public void setResults(List<RagFragmentDto> results) {
            this.results = results;
        }
    }
}