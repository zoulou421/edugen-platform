package sn.isi.edugen.service_generation.dtos;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO représentant la requête HTTP POST envoyée par {@code service-generation}
 * au microservice de recherche documentaire {@code service-rag} (Python / pgvector).
 *
 * <p>Correspondance avec la conception du mémoire :
 * <ul>
 *     <li><b>Phase 2 du pipeline RAG (Figure 10.1, étapes 7 à 9) :</b> Transmet la requête
 *     en langage naturel et les paramètres de recherche configurés par l'administrateur
 *     (Tableau 27.1).</li>
 *     <li><b>Contrainte CQ4 :</b> L'identifiant {@code utilisateurId} et {@code matiereId}
 *     sont conservés côté Java pour la traçabilité et l'audit.</li>
 * </ul>
 * </p>
 *
 * <p><b>Alignement JSON avec FastAPI ({@code app/main.py} -> {@code SearchRequest}) :</b>
 * Seuls les champs {@code query}, {@code top_k}, {@code threshold} et {@code ressource_id}
 * sont sérialisés vers {@code POST /search}.</p>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RagSearchRequestDto {

    /**
     * Question ou consigne formulée en langage naturel par l'apprenant (F6).
     * Sérialisée en JSON sous le nom {@code query} attendu par FastAPI.
     */
    @JsonProperty("query")
    private String requete;

    /**
     * Identifiant de l'apprenant à l'origine de la demande (conservé côté Java pour les logs/audit).
     */
    @JsonIgnore
    private Integer utilisateurId;

    /**
     * Identifiant de la matière concernée (conservé côté Java).
     */
    @JsonIgnore
    private Integer matiereId;

    /**
     * Nom du modèle d'embeddings actif lu depuis {@code configuration_moteur_ia} (F15).
     * Non attendu par {@code SearchRequest} côté FastAPI.
     */
    @JsonIgnore
    private String modeleEmbedding;

    /**
     * Nombre maximal de fragments pertinents (k) à retourner par la recherche vectorielle.
     * Sérialisé en JSON sous le nom {@code top_k} attendu par FastAPI.
     */
    @JsonProperty("top_k")
    private Integer nbResultats;

    /**
     * Similarité cosinus minimale requise (entre 0.0 et 1.0) pour retenir un fragment.
     * Sérialisée en JSON sous le nom {@code threshold} attendu par FastAPI.
     */
    @JsonProperty("threshold")
    private Double seuilSimilarite;

    /**
     * Identifiant optionnel d'une ressource pédagogique spécifique pour filtrer la recherche.
     * Sérialisé en JSON sous le nom {@code ressource_id} attendu par FastAPI.
     */
    @JsonProperty("ressource_id")
    private Integer ressourceId;

    /**
     * Constructeur par défaut requis par Jackson pour la sérialisation/désérialisation JSON.
     */
    public RagSearchRequestDto() {
    }

    /**
     * Constructeur conservé pour compatibilité avec {@code GenerationServiceImpl}.
     *
     * @param requete          la question ou consigne de l'apprenant
     * @param utilisateurId    l'identifiant de l'utilisateur
     * @param matiereId        l'identifiant de la matière (peut être {@code null})
     * @param modeleEmbedding  le modèle d'embeddings configuré (Tableau 27.1)
     * @param nbResultats      le nombre de résultats k attendu
     * @param seuilSimilarite  le seuil minimal de similarité cosinus
     */
    public RagSearchRequestDto(String requete,
                               Integer utilisateurId,
                               Integer matiereId,
                               String modeleEmbedding,
                               Integer nbResultats,
                               Double seuilSimilarite) {
        this.requete = requete;
        this.utilisateurId = utilisateurId;
        this.matiereId = matiereId;
        this.modeleEmbedding = modeleEmbedding;
        this.nbResultats = nbResultats;
        this.seuilSimilarite = seuilSimilarite;
    }

    // =========================================================================
    // GETTERS ET SETTERS (Java 21 pur, sans Lombok)
    // =========================================================================

    public String getRequete() {
        return requete;
    }

    public void setRequete(String requete) {
        this.requete = requete;
    }

    public Integer getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(Integer utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    public Integer getMatiereId() {
        return matiereId;
    }

    public void setMatiereId(Integer matiereId) {
        this.matiereId = matiereId;
    }

    public String getModeleEmbedding() {
        return modeleEmbedding;
    }

    public void setModeleEmbedding(String modeleEmbedding) {
        this.modeleEmbedding = modeleEmbedding;
    }

    public Integer getNbResultats() {
        return nbResultats;
    }

    public void setNbResultats(Integer nbResultats) {
        this.nbResultats = nbResultats;
    }

    public Double getSeuilSimilarite() {
        return seuilSimilarite;
    }

    public void setSeuilSimilarite(Double seuilSimilarite) {
        this.seuilSimilarite = seuilSimilarite;
    }

    public Integer getRessourceId() {
        return ressourceId;
    }

    public void setRessourceId(Integer ressourceId) {
        this.ressourceId = ressourceId;
    }
}