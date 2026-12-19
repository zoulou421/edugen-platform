package sn.isi.edugen.service_generation.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * DTO représentant un fragment documentaire retourné par {@code service-rag}
 * lors de la recherche vectorielle dans PostgreSQL / pgvector.
 *
 * <p>Correspondance avec la conception du mémoire :
 * <ul>
 *     <li><b>Phase 2 du pipeline RAG (Figure 10.1, étape 9) :</b> Contient les extraits
 *     les plus pertinents sélectionnés selon {@code nb_resultats} (k) et {@code seuil_similarite}.</li>
 *     <li><b>Contrainte CQ4 (traçabilité) :</b> Le champ {@code numero} correspond au numéro
 *     d'ordre affiché dans le Bloc 2 du prompt, et {@code fragmentId} permet de retrouver
 *     le document source exact en base.</li>
 * </ul>
 * </p>
 *
 * <p>L'annotation {@link JsonIgnoreProperties} avec {@code ignoreUnknown = true} évite toute
 * erreur si {@code service-rag} renvoie des métadonnées supplémentaires (nom du fichier, page, etc.).</p>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class RagFragmentDto {

    /**
     * Numéro d'ordre de l'extrait dans le prompt (1, 2, 3...) pour la traçabilité CQ4.
     */
    private Integer numero;

    /**
     * Identifiant technique unique du fragment dans la base documentaire / vectorielle.
     */
    private Integer fragmentId;

    /**
     * Contenu textuel de l'extrait pédagogique à injecter dans le Bloc 2 du prompt.
     */
    private String contenu;

    /**
     * Score de similarité cosinus (entre 0.0 et 1.0) calculé par pgvector.
     */
    private Double score;

    /**
     * Constructeur par défaut requis par Jackson pour la désérialisation JSON.
     */
    public RagFragmentDto() {
    }

    // =========================================================================
    // GETTERS ET SETTERS (Java 21 pur, sans Lombok)
    // =========================================================================

    public Integer getNumero() {
        return numero;
    }

    public void setNumero(Integer numero) {
        this.numero = numero;
    }

    public Integer getFragmentId() {
        return fragmentId;
    }

    public void setFragmentId(Integer fragmentId) {
        this.fragmentId = fragmentId;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }
}