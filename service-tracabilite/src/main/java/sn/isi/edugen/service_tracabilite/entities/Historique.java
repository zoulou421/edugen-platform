package sn.isi.edugen.service_tracabilite.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Entité JPA représentant une trace d'audit persistée dans la table PostgreSQL "public.historique".
 *
 * Rôle architectural dans EduGen (fonctionnalités F13 et F14 du mémoire) :
 * 1. Modéliser en Java la table relationnelle "historique" du domaine "Traçabilité" (Figure 10).
 * 2. Assurer l'enregistrement chronologique et immuable de chaque opération sensible exécutée
 *    sur la plateforme (création de compte, attribution de rôle, affectation à une matière, etc.).
 * 3. Respecter strictement les 5 colonnes existantes dans PostgreSQL afin que la validation
 *    automatique du schéma par Hibernate (spring.jpa.hibernate.ddl-auto=validate) réussisse au démarrage.
 */
@Entity // Déclare cette classe comme une entité persistante gérée par JPA / Hibernate
@Table(name = "historique", schema = "public") // Lie explicitement l'entité à la table "public.historique"
public class Historique {

    /**
     * Identifiant primaire unique de la trace d'audit.
     * Correspond à la colonne "id" (INTEGER / SERIAL NOT NULL) dans PostgreSQL.
     */
    @Id // Désigne cet attribut comme la clé primaire de la table
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Délègue l'auto-incrémentation à la séquence SERIAL de PostgreSQL
    @Column(name = "id", nullable = false) // Mappe l'attribut sur la colonne non nulle "id"
    private Integer id;

    /**
     * Identifiant de l'utilisateur ayant déclenché ou subi l'action tracée.
     * Correspond à la clé étrangère logique "utilisateur_id" (INTEGER NULL) vers "public.utilisateur(id)".
     * Reste nullable car certaines actions techniques automatisées (système) n'ont pas d'acteur humain direct.
     */
    @Column(name = "utilisateur_id") // Mappe l'attribut sur la colonne "utilisateur_id"
    private Integer utilisateurId;

    /**
     * Code normalisé identifiant la nature de l'opération réalisée.
     * Exemples : "CREATION_UTILISATEUR", "ATTRIBUTION_ROLE", "AFFECTATION_MATIERE".
     * Correspond à la colonne "action" (VARCHAR NOT NULL) dans PostgreSQL.
     */
    @Column(name = "action", nullable = false) // Colonne obligatoire : toute trace doit décrire une action
    private String action;

    /**
     * Horodatage exact (date et heure à la microseconde près) de la survenue de l'événement.
     * Correspond à la colonne "date_heure" (TIMESTAMP WITHOUT TIME ZONE) dans PostgreSQL.
     */
    @Column(name = "date_heure") // Mappe l'attribut sur la colonne "date_heure"
    private LocalDateTime dateHeure;

    /**
     * Description textuelle détaillée et lisible par un administrateur pour l'audit.
     * Intègre en préfixe le nom du microservice source (ex : "[service-utilisateurs] ...").
     * Correspond à la colonne "details" (TEXT) dans PostgreSQL.
     */
    @Column(name = "details", columnDefinition = "TEXT") // Utilise le type TEXT illimité de PostgreSQL
    private String details;

    /**
     * Constructeur sans argument obligatoire pour la spécification JPA.
     * Utilisé par Hibernate lors de l'instanciation des objets lus depuis la base de données.
     */
    public Historique() {
    }

    /**
     * Constructeur d'initialisation complète utilisé lors de la création d'une nouvelle trace d'audit.
     * L'identifiant {@code id} n'est pas passé car il est généré automatiquement par PostgreSQL à l'insertion.
     *
     * @param utilisateurId Identifiant de l'utilisateur concerné (peut être null)
     * @param action        Code normalisé de l'opération exécutée
     * @param dateHeure     Horodatage précis de l'événement
     * @param details       Description détaillée incluant le microservice source
     */
    public Historique(Integer utilisateurId, String action, LocalDateTime dateHeure, String details) {
        this.utilisateurId = utilisateurId;
        this.action = action;
        this.dateHeure = dateHeure;
        this.details = details;
    }

    /**
     * Callback JPA exécuté automatiquement juste avant l'instruction SQL INSERT.
     * Garantit qu'aucune trace n'est enregistrée sans horodatage si l'événement source n'en avait pas.
     */
    @PrePersist
    public void prePersist() {
        // Si la date/heure n'a pas été fournie par le producteur Kafka, on capture l'instant présent
        if (this.dateHeure == null) {
            this.dateHeure = LocalDateTime.now();
        }
    }

    // =========================================================================
    // ACCESSEURS ET MUTATEURS (GETTERS & SETTERS EXPLICITES SANS LOMBOK)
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

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(LocalDateTime dateHeure) {
        this.dateHeure = dateHeure;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}