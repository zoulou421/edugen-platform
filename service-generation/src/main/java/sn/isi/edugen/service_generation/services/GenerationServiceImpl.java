package sn.isi.edugen.service_generation.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import sn.isi.edugen.service_generation.clients.PedagogiqueClient;
import sn.isi.edugen.service_generation.clients.RagClient;
import sn.isi.edugen.service_generation.dtos.ConfigurationMoteurIaDto;
import sn.isi.edugen.service_generation.dtos.GenerationRequestDto;
import sn.isi.edugen.service_generation.dtos.GenerationResponseDto;
import sn.isi.edugen.service_generation.dtos.OllamaRequestDto;
import sn.isi.edugen.service_generation.dtos.OllamaResponseDto;
import sn.isi.edugen.service_generation.dtos.RagFragmentDto;
import sn.isi.edugen.service_generation.dtos.RagSearchRequestDto;
import sn.isi.edugen.service_generation.events.AuditEventProducer;
import sn.isi.edugen.service_generation.exceptions.LlmGenerationException;
import sn.isi.edugen.service_generation.exceptions.RagServiceException;

import java.util.List;

/**
 * Implémentation de {@link GenerationService} orchestrant le pipeline complet RAG,
 * la persistance dans {@code service-pedagogique} et la journalisation Kafka
 * (fonctionnalités <b>F7</b>, <b>F8</b>, <b>F10</b>, <b>F13</b>, <b>F15</b>).
 *
 * <p>Étapes suivies (Figure 10.1 &amp; section 3.2.2.5 du mémoire) :
 * <ol>
 *     <li>Lecture de la configuration active depuis {@link ConfigurationMoteurIaService} (F15).</li>
 *     <li>Appel à {@code service-rag} via {@link RagClient} pour récupérer les fragments pertinents.</li>
 *     <li>Vérification de suffisance documentaire (retour {@code "insuffisant"} si aucun fragment).</li>
 *     <li>Construction du prompt structuré en 4 blocs avec les extraits numérotés.</li>
 *     <li>Appel à Ollama ({@code /api/generate}) avec validation stricte du JSON (CQ3) et relances.</li>
 *     <li>Persistance du cours généré dans {@code service-pedagogique} via {@link PedagogiqueClient} (F8 / P12).</li>
 *     <li>Publication d'un événement d'audit sur Kafka ({@code evenements.audit}) via {@link AuditEventProducer} (F13).</li>
 * </ol>
 * </p>
 */
@Service
public class GenerationServiceImpl implements GenerationService {

    private static final Logger log = LoggerFactory.getLogger(GenerationServiceImpl.class);

    private final ConfigurationMoteurIaService configurationService;
    private final RagClient ragClient;
    private final PedagogiqueClient pedagogiqueClient;
    private final AuditEventProducer auditEventProducer;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;
    private final String ollamaBaseUrl;

    /**
     * Constructeur avec injection de dépendances (Java 21 pur, sans Lombok).
     *
     * @param configurationService service de lecture des paramètres actifs du moteur d'IA (F15)
     * @param ragClient            client HTTP vers {@code service-rag} (recherche vectorielle pgvector)
     * @param pedagogiqueClient    client HTTP vers {@code service-pedagogique} (persistance des cours F8/P12)
     * @param auditEventProducer   producteur Kafka vers {@code evenements.audit} (F13)
     * @param objectMapper         parseur JSON Jackson utilisé pour valider la sortie du LLM (CQ3)
     * @param ollamaBaseUrl        URL de base du serveur Ollama (ex. {@code http://127.0.0.1:11434})
     */
    public GenerationServiceImpl(
            ConfigurationMoteurIaService configurationService,
            RagClient ragClient,
            PedagogiqueClient pedagogiqueClient,
            AuditEventProducer auditEventProducer,
            ObjectMapper objectMapper,
            @Value("${edugen.ollama.base-url:http://127.0.0.1:11434}") String ollamaBaseUrl) {
        this.configurationService = configurationService;
        this.ragClient = ragClient;
        this.pedagogiqueClient = pedagogiqueClient;
        this.auditEventProducer = auditEventProducer;
        this.objectMapper = objectMapper;
        this.ollamaBaseUrl = ollamaBaseUrl;
        this.restClient = RestClient.builder()
                .baseUrl(ollamaBaseUrl)
                .build();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GenerationResponseDto genererReponse(GenerationRequestDto request) {
        return executerGeneration(request, false, "GENERATION_REPONSE");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GenerationResponseDto genererCours(GenerationRequestDto request) {
        return executerGeneration(request, true, "GENERATION_COURS");
    }

    /**
     * Factorise le pipeline complet (RAG -> Ollama -> Persistance -> Audit Kafka) pour F7 et F8.
     *
     * @param request       la demande de l'apprenant
     * @param estCours      {@code true} pour F8 (cours), {@code false} pour F7 (réponse)
     * @param typeEvenement libellé d'audit Kafka ({@code "GENERATION_COURS"} ou {@code "GENERATION_REPONSE"})
     * @return le DTO de réponse validé conforme au schéma CQ3
     */
    private GenerationResponseDto executerGeneration(
            GenerationRequestDto request,
            boolean estCours,
            String typeEvenement) {

        Integer utilisateurId = request.getUtilisateurId();

        try {
            ConfigurationMoteurIaDto config = configurationService.getConfigurationActive();
            List<RagFragmentDto> fragments = rechercherFragments(request, config);

            if (fragments.isEmpty()) {
                String message = estCours
                        ? "Les documents disponibles ne contiennent pas assez d'informations pour générer ce cours."
                        : "Les documents disponibles ne contiennent pas assez d'informations pour répondre à votre question.";

                log.info("Aucun fragment pertinent trouvé pour {} (utilisateur {})", typeEvenement, utilisateurId);
                auditEventProducer.publierEvenement(typeEvenement, utilisateurId, "INSUFFISANT", message);
                return GenerationResponseDto.insuffisant(message);
            }

            String prompt = estCours
                    ? construirePromptCours(request, fragments)
                    : construirePromptQuestion(request, fragments);

            GenerationResponseDto response = appelerLlmAvecValidationJson(config, prompt, estCours);

            if ("insuffisant".equalsIgnoreCase(response.getStatut())) {
                auditEventProducer.publierEvenement(typeEvenement, utilisateurId, "INSUFFISANT", response.getMessage());
            } else {
                // Persistance dans service-pedagogique pour validation enseignant (P12)
                if (estCours) {
                    pedagogiqueClient.enregistrerCours(
                            request.getUtilisateurId(),
                            request.getMatiereId(),
                            response.getTitre(),
                            request.getConsigne(),
                            response.getContenu(),
                            response.getNiveau()
                    );
                }

                auditEventProducer.publierEvenement(
                        typeEvenement,
                        utilisateurId,
                        "SUCCES",
                        "Contenu généré avec succès (modèle=" + config.getModeleLlm() + ")."
                );
            }

            return response;

        } catch (RagServiceException | LlmGenerationException ex) {
            auditEventProducer.publierEvenement(typeEvenement, utilisateurId, "ERREUR", ex.getMessage());
            throw ex;
        }
    }

    /**
     * Interroge {@code service-rag} en transmettant les paramètres dynamiques du Tableau 27.1.
     */
    private List<RagFragmentDto> rechercherFragments(
            GenerationRequestDto request,
            ConfigurationMoteurIaDto config) {

        RagSearchRequestDto ragRequest = new RagSearchRequestDto(
                request.getConsigne(),
                request.getUtilisateurId(),
                request.getMatiereId(),
                config.getModeleEmbedding(),
                config.getNbResultats(),
                config.getSeuilSimilarite()
        );
        return ragClient.rechercherFragments(ragRequest);
    }

    /**
     * Formate les fragments retournés par {@code service-rag} en extraits numérotés
     * ({@code [1] ...}, {@code [2] ...}) pour le Bloc 2 du prompt (traçabilité CQ4).
     */
    private String formaterExtraits(List<RagFragmentDto> fragments) {
        StringBuilder sb = new StringBuilder();
        int index = 1;
        for (RagFragmentDto fragment : fragments) {
            int numero = (fragment.getNumero() != null) ? fragment.getNumero() : index;
            String contenu = (fragment.getContenu() != null) ? fragment.getContenu().trim() : "";
            sb.append("[").append(numero).append("] ").append(contenu).append("\n\n");
            index++;
        }
        return sb.toString().trim();
    }

    /**
     * Appelle Ollama en boucle jusqu'à obtenir un JSON conforme au schéma attendu (CQ3)
     * ou jusqu'à épuisement du nombre maximal de tentatives ({@code nbTentatives}).
     */
    private GenerationResponseDto appelerLlmAvecValidationJson(
            ConfigurationMoteurIaDto config,
            String prompt,
            boolean estCours) {

        int maxTentatives = (config.getNbTentatives() != null && config.getNbTentatives() > 0)
                ? config.getNbTentatives()
                : 3;

        Exception derniereErreur = null;

        for (int tentative = 1; tentative <= maxTentatives; tentative++) {
            try {
                log.info("Appel LLM Ollama (modèle={}, tentative={}/{}, url={})",
                        config.getModeleLlm(), tentative, maxTentatives, ollamaBaseUrl);

                OllamaRequestDto ollamaRequest = new OllamaRequestDto(
                        config.getModeleLlm(),
                        prompt,
                        "json",
                        false
                );

                OllamaResponseDto ollamaResponse = restClient.post()
                        .uri("/api/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(ollamaRequest)
                        .retrieve()
                        .body(OllamaResponseDto.class);

                if (ollamaResponse == null || ollamaResponse.getResponse() == null
                        || ollamaResponse.getResponse().isBlank()) {
                    throw new LlmGenerationException("La réponse retournée par Ollama est vide.");
                }

                GenerationResponseDto dto = objectMapper.readValue(
                        ollamaResponse.getResponse(),
                        GenerationResponseDto.class
                );

                if (estSchemaValide(dto, estCours)) {
                    return dto;
                }

                throw new LlmGenerationException("Le JSON généré ne respecte pas le schéma CQ3 attendu.");

            } catch (Exception ex) {
                derniereErreur = ex;
                log.warn("Tentative {}/{} échouée lors de la génération LLM : {}",
                        tentative, maxTentatives, ex.getMessage());
            }
        }

        throw new LlmGenerationException(
                "Impossible d'obtenir une réponse JSON conforme après " + maxTentatives + " tentatives.",
                derniereErreur
        );
    }

    /**
     * Vérifie que le DTO désérialisé respecte strictement les schémas de la section 3.2.2.5 (CQ3).
     */
    private boolean estSchemaValide(GenerationResponseDto dto, boolean estCours) {
        if (dto == null || dto.getStatut() == null) {
            return false;
        }

        if ("insuffisant".equalsIgnoreCase(dto.getStatut())) {
            return dto.getMessage() != null && !dto.getMessage().isBlank();
        }

        if (!"ok".equalsIgnoreCase(dto.getStatut())) {
            return false;
        }

        if (estCours) {
            return dto.getTitre() != null && !dto.getTitre().isBlank()
                    && dto.getContenu() != null && !dto.getContenu().isBlank();
        } else {
            return dto.getReponse() != null && !dto.getReponse().isBlank();
        }
    }

    /**
     * Construit le prompt à 4 blocs pour une question en langage naturel (F7).
     */
    private String construirePromptQuestion(GenerationRequestDto request, List<RagFragmentDto> fragments) {
        return """
                [BLOC 1 - CONSIGNES]
                Tu es l'assistant pédagogique de la plateforme EduGen.
                Réponds uniquement en français, uniquement à partir des extraits ci-dessous,
                et uniquement en JSON valide, sans texte hors JSON.

                [BLOC 2 - EXTRAITS DOCUMENTAIRES]
                %s

                [BLOC 3 - QUESTION DE L'APPRENANT]
                %s

                [BLOC 4 - SCHÉMA JSON ATTENDU]
                Si tu peux répondre : {"statut":"ok","reponse":"...","sources":[1,2]}
                Sinon : {"statut":"insuffisant","message":"Les extraits fournis ne permettent pas de répondre."}
                """.formatted(formaterExtraits(fragments), request.getConsigne());
    }

    /**
     * Construit le prompt à 4 blocs pour la génération d'un cours personnalisé (F8).
     */
    private String construirePromptCours(GenerationRequestDto request, List<RagFragmentDto> fragments) {
        String niveau = (request.getNiveau() != null && !request.getNiveau().isBlank())
                ? request.getNiveau()
                : "Non précisé";

        return """
                [BLOC 1 - CONSIGNES]
                Tu es l'assistant pédagogique de la plateforme EduGen.
                Génère un cours structuré en français, uniquement à partir des extraits ci-dessous,
                et uniquement en JSON valide, sans texte hors JSON.

                [BLOC 2 - EXTRAITS DOCUMENTAIRES]
                %s

                [BLOC 3 - DEMANDE DE L'APPRENANT]
                Niveau visé : %s
                Consigne : %s

                [BLOC 4 - SCHÉMA JSON ATTENDU]
                Si tu peux générer le cours : {"statut":"ok","titre":"...","niveau":"%s","contenu":"...","sources":[1,2]}
                Sinon : {"statut":"insuffisant","message":"Les extraits fournis ne permettent pas de générer ce cours."}
                """.formatted(formaterExtraits(fragments), niveau, request.getConsigne(), niveau);
    }
}