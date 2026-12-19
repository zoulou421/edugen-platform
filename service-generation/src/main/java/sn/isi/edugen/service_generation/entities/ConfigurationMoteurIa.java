package sn.isi.edugen.service_generation.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Entité JPA représentant la configuration dynamique du moteur d'intelligence artificielle
 * de la plateforme EduGen.
 *
 * <p>Correspondance avec la conception du mémoire :
 * <ul>
 *     <li><b>Table PostgreSQL :</b> {@code configuration_moteur_ia} (Figure 10 &amp; Tableau 26).</li>
 *     <li><b>Fonctionnalité couverte :</b> F15 (Configurer le moteur d'IA par l'administrateur).</li>
 *     <li><b>Paramètres RAG pilotés :</b> Tableau 27.1 (modèle d'embeddings, modèle LLM, taille des
 *     fragments, chevauchement, nombre de résultats k, seuil de similarité, nombre de tentatives).</li>
 * </ul>
 * </p>
 *
 * <p><b>Principe architectural :</b> Aucun paramètre IA n'est figé dans le code.
 * À chaque demande de génération (F7, F8), {@code service-generation} lit cette configuration
 * pour connaître le modèle LLM à appeler, le nombre de tentatives autorisées, etc.</p>
 */
@Entity
@Table(name = "configuration_moteur_ia")
public class ConfigurationMoteurIa {

    /**
     * Identifiant technique unique (clé primaire auto-incrémentée via PostgreSQL SERIAL/IDENTITY).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Identifiant de l'administrateur ayant effectué ou mis à jour cette configuration.
     *
     * <p>Correspond à la clé étrangère {@code utilisateur_id} de la Figure 10 vers la table
     * {@code utilisateur} (gérée par {@code service-utilisateurs}). On stocke uniquement l'ID
     * afin de respecter le découplage entre microservices.</p>
     */
    @Column(name = "utilisateur_id", nullable = false)
    private Integer utilisateurId;

    /**
     * Nom du modèle de langage (LLM) utilisé pour la génération des réponses, des cours et des quiz
     * (ex. {@code "llama3.2"}, {@code "mistral"}, etc. via Ollama).
     *
     * <p><b>Effet d'une modification (Tableau 27.1) :</b> immédiat dès la demande suivante.</p>
     */
    @Column(name = "modele_llm", nullable = false, length = 100)
    private String modeleLlm;

    /**
     * Nom du modèle d'embeddings utilisé pour vectoriser les fragments de documents
     * lors de l'indexation et les requêtes des apprenants lors de la recherche RAG.
     *
     * <p><b>Attention (section 3.2.2.5) :</b> modifier ce modèle rend incomparables les vecteurs
     * déjà stockés dans {@code fragment_document} (pgvector) ; une réindexation complète du corpus
     * est alors nécessaire.</p>
     */
    @Column(name = "modele_embedding", nullable = false, length = 100)
    private String modeleEmbedding;

    /**
     * Taille maximale (en nombre de caractères ou de tokens selon la stratégie du {@code service-rag})
     * de chaque fragment extrait d'une ressource pédagogique.
     *
     * <p><b>Effet d'une modification :</b> ne s'applique qu'aux nouvelles ressources indexées
     * (sauf réindexation complète).</p>
     */
    @Column(name = "taille_fragment", nullable = false)
    private Integer tailleFragment;

    /**
     * Taille du chevauchement (overlap) entre deux fragments consécutifs.
     *
     * <p>Évite qu'une idée ou une phrase située à la frontière de deux fragments soit coupée
     * lors du découpage (section 3.2.2.5).</p>
     */
    @Column(name = "chevauchement")
    private Integer chevauchement;

    /**
     * Nombre maximal de fragments pertinents ({@code k}) retournés par la recherche vectorielle
     * (similarité cosinus) et transmis au modèle de langage dans le prompt.
     *
     * <p><b>Effet d'une modification :</b> immédiat dès la demande suivante.</p>
     */
    @Column(name = "nb_resultats", nullable = false)
    private Integer nbResultats;

    /**
     * Seuil minimal de similarité cosinus (entre {@code 0.0} et {@code 1.0}) qu'un fragment doit
     * atteindre pour être retenu dans le contexte RAG.
     *
     * <p>Si aucun fragment n'atteint ce seuil, le système déclare une <b>insuffisance documentaire</b>
     * et n'appelle pas le LLM (contraintes CQ3 et CQ4).</p>
     */
    @Column(name = "seuil_similarite")
    private Double seuilSimilarite;

    /**
     * Nombre maximal de relances autorisées auprès du LLM lorsque la réponse générée
     * ne respecte pas le schéma JSON attendu ou les règles métier (validation CQ3).
     *
     * <p>En cas d'échec après toutes les tentatives, une erreur est retournée à l'utilisateur
     * et journalisée dans {@code evenements.audit} (F13).</p>
     */
    @Column(name = "nb_tentatives")
    private Integer nbTentatives;

    /**
     * Date et heure de la dernière création ou modification de cette configuration.
     * Mise à jour automatiquement par JPA via {@link #onSave()}.
     */
    @Column(name = "date_mise_a_jour", nullable = false)
    private LocalDateTime dateMiseAJour;

    /**
     * Constructeur par défaut sans argument requis par JPA/Hibernate
     * pour instancier l'entité par réflexion.
     */
    public ConfigurationMoteurIa() {
    }

    /**
     * Callback JPA exécuté automatiquement avant toute insertion ({@code INSERT})
     * ou mise à jour ({@code UPDATE}) en base de données.
     *
     * <p>Garantit que {@link #dateMiseAJour} reflète toujours l'instant exact de la sauvegarde.</p>
     */
    @PrePersist
    @PreUpdate
    protected void onSave() {
        this.dateMiseAJour = LocalDateTime.now();
    }

    // =========================================================================
    // GETTERS ET SETTERS (Java 21 pur, sans Lombok)
    // =========================================================================

    /**
     * Retourne l'identifiant unique de la configuration.
     * @return l'identifiant technique en base
     */
    public Integer getId() {
        return id;
    }

    /**
     * Définit l'identifiant unique de la configuration.
     * @param id l'identifiant technique en base
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Retourne l'identifiant de l'administrateur auteur de la configuration.
     * @return l'ID de l'utilisateur administrateur
     */
    public Integer getUtilisateurId() {
        return utilisateurId;
    }

    /**
     * Définit l'identifiant de l'administrateur auteur de la configuration.
     * @param utilisateurId l'ID de l'utilisateur administrateur
     */
    public void setUtilisateurId(Integer utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    /**
     * Retourne le nom du modèle de langage (LLM) configuré.
     * @return le nom du modèle LLM (ex. "llama3.2")
     */
    public String getModeleLlm() {
        return modeleLlm;
    }

    /**
     * Définit le nom du modèle de langage (LLM) à utiliser.
     * @param modeleLlm le nom du modèle LLM
     */
    public void setModeleLlm(String modeleLlm) {
        this.modeleLlm = modeleLlm;
    }

    /**
     * Retourne le nom du modèle d'embeddings configuré.
     * @return le nom du modèle de vectorisation
     */
    public String getModeleEmbedding() {
        return modeleEmbedding;
    }

    /**
     * Définit le nom du modèle d'embeddings à utiliser.
     * @param modeleEmbedding le nom du modèle de vectorisation
     */
    public void setModeleEmbedding(String modeleEmbedding) {
        this.modeleEmbedding = modeleEmbedding;
    }

    /**
     * Retourne la taille maximale des fragments de document.
     * @return la taille de découpage (chunk size)
     */
    public Integer getTailleFragment() {
        return tailleFragment;
    }

    /**
     * Définit la taille maximale des fragments de document.
     * @param tailleFragment la taille de découpage (chunk size)
     */
    public void setTailleFragment(Integer tailleFragment) {
        this.tailleFragment = tailleFragment;
    }

    /**
     * Retourne le chevauchement entre deux fragments consécutifs.
     * @return la taille du chevauchement (overlap)
     */
    public Integer getChevauchement() {
        return chevauchement;
    }

    /**
     * Définit le chevauchement entre deux fragments consécutifs.
     * @param chevauchement la taille du chevauchement (overlap)
     */
    public void setChevauchement(Integer chevauchement) {
        this.chevauchement = chevauchement;
    }

    /**
     * Retourne le nombre de fragments pertinents (k) à récupérer lors de la recherche RAG.
     * @return le paramètre top-k
     */
    public Integer getNbResultats() {
        return nbResultats;
    }

    /**
     * Définit le nombre de fragments pertinents (k) à récupérer lors de la recherche RAG.
     * @param nbResultats le paramètre top-k
     */
    public void setNbResultats(Integer nbResultats) {
        this.nbResultats = nbResultats;
    }

    /**
     * Retourne le seuil minimal de similarité cosinus exigé pour retenir un fragment.
     * @return le seuil de similarité (ex. 0.45)
     */
    public Double getSeuilSimilarite() {
        return seuilSimilarite;
    }

    /**
     * Définit le seuil minimal de similarité cosinus exigé pour retenir un fragment.
     * @param seuilSimilarite le seuil de similarité
     */
    public void setSeuilSimilarite(Double seuilSimilarite) {
        this.seuilSimilarite = seuilSimilarite;
    }

    /**
     * Retourne le nombre maximal de tentatives autorisées en cas de réponse LLM non conforme.
     * @return le nombre de relances
     */
    public Integer getNbTentatives() {
        return nbTentatives;
    }

    /**
     * Définit le nombre maximal de tentatives autorisées en cas de réponse LLM non conforme.
     * @param nbTentatives le nombre de relances
     */
    public void setNbTentatives(Integer nbTentatives) {
        this.nbTentatives = nbTentatives;
    }

    /**
     * Retourne la date et l'heure de la dernière mise à jour de cette configuration.
     * @return la date de dernière modification
     */
    public LocalDateTime getDateMiseAJour() {
        return dateMiseAJour;
    }

    /**
     * Définit la date et l'heure de la dernière mise à jour.
     * @param dateMiseAJour la date de dernière modification
     */
    public void setDateMiseAJour(LocalDateTime dateMiseAJour) {
        this.dateMiseAJour = dateMiseAJour;
    }
}