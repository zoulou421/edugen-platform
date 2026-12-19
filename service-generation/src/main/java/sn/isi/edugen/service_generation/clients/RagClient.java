package sn.isi.edugen.service_generation.clients;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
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
 *
 * <p>Correspondance avec la conception du mémoire :
 * <ul>
 *     <li><b>Phase 2 du pipeline RAG (Figure 10.1, étapes 7 à 9) :</b> Récupère les fragments
 *     pertinents du corpus pédagogique correspondant à la requête de l'apprenant.</li>
 *     <li><b>Contrainte CQ4 :</b> Transmet l'identifiant de l'utilisateur et la matière afin
 *     de restreindre la recherche aux documents autorisés et garantir la traçabilité des sources.</li>
 * </ul>
 * </p>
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
     * Interroge {@code service-rag} pour récupérer les fragments documentaires pertinents.
     *
     * @param request paramètres de recherche (requête, utilisateur, matière, k, seuil, modèle d'embedding)
     * @return la liste des fragments pertinents trouvés (vide si aucun ne dépasse le seuil)
     * @throws RagServiceException si la communication avec {@code service-rag} échoue
     */
    public List<RagFragmentDto> rechercherFragments(RagSearchRequestDto request) {
        try {
            log.info("Appel à service-rag ({}/api/v1/rag/search) pour l'utilisateur {}",
                    ragBaseUrl, request.getUtilisateurId());

            List<RagFragmentDto> fragments = restClient.post()
                    .uri("/api/v1/rag/search")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<RagFragmentDto>>() {});

            return (fragments != null) ? fragments : Collections.emptyList();

        } catch (Exception ex) {
            log.error("Échec de la communication avec service-rag ({}) : {}", ragBaseUrl, ex.getMessage());
            throw new RagServiceException(
                    "Impossible de contacter le service de recherche documentaire (service-rag).",
                    ex
            );
        }
    }
}