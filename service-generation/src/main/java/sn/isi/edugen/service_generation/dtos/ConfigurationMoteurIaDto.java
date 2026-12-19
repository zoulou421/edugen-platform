package sn.isi.edugen.service_generation.dtos;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * DTO (Data Transfer Object) utilisé pour exposer et mettre à jour la configuration
 * du moteur d'intelligence artificielle (fonctionnalité F15).
 *
 * <p>Correspondance avec la conception du mémoire :
 * <ul>
 *     <li><b>Table PostgreSQL :</b> {@code configuration_moteur_ia} (Figure 10 &amp; Tableau 26).</li>
 *     <li><b>Paramètres gérés :</b> Tableau 27.1 (section 3.2.2.5).</li>
 *     <li><b>Usage :</b> Entrée (requête PUT/POST de l'administrateur) et sortie (réponse GET)
 *     de l'API REST de configuration.</li>
 * </ul>
 * </p>
 */
public class ConfigurationMoteurIaDto {

    /**
     * Identifiant unique de la configuration en base (peut être null lors d'une création).
     */
    private Integer id;

    /**
     * Identifiant de l'administrateur qui effectue ou a effectué la mise à jour (F15).
     */
    @NotNull(message = "L'identifiant de l'utilisateur administrateur est obligatoire.")
    private Integer utilisateurId;

    /**
     * Nom du modèle de langage (LLM) utilisé pour générer les réponses et les cours
     * (ex. "llama3.2", "mistral").
     * Effet immédiat dès la demande suivante.
     */
    @NotBlank(message = "Le modèle LLM est obligatoire.")
    @Size(max = 100, message = "Le nom du modèle LLM ne doit pas dépasser 100 caractères.")
    private String modeleLlm;

    /**
     * Nom du modèle d'embeddings utilisé pour la vectorisation des fragments et des requêtes.
     * Une modification impose une réindexation complète du corpus documentaire.
     */
    @NotBlank(message = "Le modèle d'embeddings est obligatoire.")
    @Size(max = 100, message = "Le nom du modèle d'embeddings ne doit pas dépasser 100 caractères.")
    private String modeleEmbedding;

    /**
     * Longueur maximale de texte de chaque fragment lors du découpage (chunking).
     */
    @NotNull(message = "La taille des fragments est obligatoire.")
    @Min(value = 50, message = "La taille des fragments doit être d'au moins 50.")
    private Integer tailleFragment;

    /**
     * Texte partagé (overlap) entre deux fragments consécutifs pour préserver le contexte.
     */
    @Min(value = 0, message = "Le chevauchement ne peut pas être négatif.")
    private Integer chevauchement;

    /**
     * Nombre de fragments pertinents (k) retournés par la recherche vectorielle RAG.
     */
    @NotNull(message = "Le nombre de résultats (k) est obligatoire.")
    @Min(value = 1, message = "Le nombre de résultats doit être au moins égal à 1.")
    private Integer nbResultats;

    /**
     * Similarité cosinus minimale (entre 0.0 et 1.0) pour retenir un fragment documentaire.
     * Si aucun fragment n'atteint ce seuil, une insuffisance documentaire est signalée (CQ3/CQ4).
     */
    @DecimalMin(value = "0.0", message = "Le seuil de similarité doit être >= 0.0.")
    @DecimalMax(value = "1.0", message = "Le seuil de similarité doit être <= 1.0.")
    private Double seuilSimilarite;

    /**
     * Nombre maximal de relances autorisées auprès du LLM si le JSON retourné est non conforme (CQ3).
     */
    @Min(value = 1, message = "Le nombre de tentatives doit être au moins égal à 1.")
    private Integer nbTentatives;

    /**
     * Date et heure de la dernière mise à jour (renseignée côté serveur).
     */
    private LocalDateTime dateMiseAJour;

    /**
     * Constructeur par défaut sans argument requis par Jackson pour la désérialisation JSON.
     */
    public ConfigurationMoteurIaDto() {
    }

    // =========================================================================
    // GETTERS ET SETTERS (Java 21 pur, sans Lombok)
    // =========================================================================

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(Integer utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    public String getModeleLlm() {
        return modeleLlm;
    }

    public void setModeleLlm(String modeleLlm) {
        this.modeleLlm = modeleLlm;
    }

    public String getModeleEmbedding() {
        return modeleEmbedding;
    }

    public void setModeleEmbedding(String modeleEmbedding) {
        this.modeleEmbedding = modeleEmbedding;
    }

    public Integer getTailleFragment() {
        return tailleFragment;
    }

    public void setTailleFragment(Integer tailleFragment) {
        this.tailleFragment = tailleFragment;
    }

    public Integer getChevauchement() {
        return chevauchement;
    }

    public void setChevauchement(Integer chevauchement) {
        this.chevauchement = chevauchement;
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

    public Integer getNbTentatives() {
        return nbTentatives;
    }

    public void setNbTentatives(Integer nbTentatives) {
        this.nbTentatives = nbTentatives;
    }

    public LocalDateTime getDateMiseAJour() {
        return dateMiseAJour;
    }

    public void setDateMiseAJour(LocalDateTime dateMiseAJour) {
        this.dateMiseAJour = dateMiseAJour;
    }
}