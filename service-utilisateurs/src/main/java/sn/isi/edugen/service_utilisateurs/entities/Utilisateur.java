package sn.isi.edugen.service_utilisateurs.entities;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Entité JPA représentant un utilisateur de la plateforme EduGen
 * (Administrateur, Enseignant ou Apprenant), synchronisée avec l'identifiant
 * unique (claim "sub") émis par le serveur d'identité Keycloak.
 *
 * Rôle architectural :
 * Cette classe mappe la table centrale "public.utilisateur" dans PostgreSQL.
 * Elle sert de référence primaire pour les associations avec les rôles
 * ("utilisateur_role"), les matières ("utilisateur_matiere") et la traçabilité ("historique").
 */
@Entity // Déclare cette classe comme une entité persistante gérée par JPA/Hibernate
@Table(name = "utilisateur") // Mappe explicitement la table SQL "utilisateur" dans PostgreSQL
public class Utilisateur {

    /**
     * Identifiant interne auto-incrémenté (clé primaire) de l'utilisateur dans PostgreSQL.
     * Utilisé comme clé étrangère dans toutes les tables relationnelles du système.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Utilise la séquence PostgreSQL (utilisateur_id_seq)
    private Integer id;

    /**
     * Identifiant universel (UUID) provenant du champ "sub" (Subject) du jeton JWT Keycloak.
     * Permet de faire correspondre un compte SSO Keycloak avec son profil métier en base.
     * La contrainte unique = true garantit qu'un compte Keycloak n'est lié qu'à un seul profil local.
     */
    @Column(name = "keycloak_id", length = 100, unique = true)
    private String keycloakId;

    /**
     * Nom de famille de l'utilisateur (champ obligatoire VARCHAR(100)).
     */
    @Column(name = "nom", length = 100, nullable = false)
    private String nom;

    /**
     * Prénom(s) de l'utilisateur (champ obligatoire VARCHAR(100)).
     */
    @Column(name = "prenom", length = 100, nullable = false)
    private String prenom;

    /**
     * Adresse électronique professionnelle ou académique de l'utilisateur (ex: "admin@isi.sn").
     * Sert d'identifiant de connexion et doit être strictement unique en base.
     */
    @Column(name = "email", length = 150, nullable = false, unique = true)
    private String email;

    /**
     * État administratif du compte utilisateur (ex: "ACTIF", "SUSPENDU", "INACTIF").
     * Initialisé par défaut à "ACTIF" lors de la création de l'objet.
     */
    @Column(name = "statut", length = 30)
    private String statut = "ACTIF";

    /**
     * Date calendrier d'enregistrement du profil dans la base de données EduGen.
     */
    @Column(name = "date_creation")
    private LocalDate dateCreation;

    /**
     * Ensemble des rôles attribués à l'utilisateur (relation Plusieurs-à-Plusieurs).
     *
     * - fetch = FetchType.EAGER : Indique à Hibernate de charger systématiquement les rôles
     *   en même temps que l'utilisateur (indispensable car les rôles sont toujours affichés
     *   dans le profil /me et vérifiés lors des contrôles d'accès).
     * - @JoinTable : Configure la table d'association SQL "utilisateur_role" reliant
     *   la colonne "utilisateur_id" à la colonne "role_id".
     * - Set<Role> (HashSet) : Garantit l'absence de rôles en doublon pour un même utilisateur.
     */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "utilisateur_role",
            joinColumns = @JoinColumn(name = "utilisateur_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    /**
     * Ensemble des matières affectées à l'utilisateur (principalement un Enseignant)
     * via la table de jointure PostgreSQL "utilisateur_matiere" (relation Plusieurs-à-Plusieurs).
     *
     * - fetch = FetchType.EAGER : Charge immédiatement les matières associées lors de la lecture
     *   de l'utilisateur afin d'éviter toute LazyInitializationException lors de la conversion DTO.
     * - @JoinTable : Configure la table de liaison "utilisateur_matiere" reliant
     *   la clé étrangère "utilisateur_id" à la clé étrangère "matiere_id".
     * - Set<Matiere> (HashSet) : Garantit qu'une même matière ne soit jamais affectée en double.
     */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "utilisateur_matiere",
            joinColumns = @JoinColumn(name = "utilisateur_id"),
            inverseJoinColumns = @JoinColumn(name = "matiere_id")
    )
    private Set<Matiere> matieres = new HashSet<>();

    /**
     * Callback du cycle de vie JPA exécuté automatiquement par Hibernate juste avant
     * la première insertion (INSERT) de l'entité dans PostgreSQL.
     *
     * Garantit qu'aucun utilisateur ne soit inséré sans statut ni date de création,
     * même si ces attributs n'ont pas été renseignés manuellement au préalable.
     */
    @PrePersist
    protected void onCreate() {
        if (this.statut == null) {
            this.statut = "ACTIF";
        }
        if (this.dateCreation == null) {
            this.dateCreation = LocalDate.now();
        }
    }

    /**
     * Constructeur sans argument obligatoire pour JPA/Hibernate
     * afin d'instancier l'entité par réflexion lors des requêtes SQL SELECT.
     */
    public Utilisateur() {
    }

    // =========================================================================
    // GETTERS ET SETTERS (Accesseurs et Mutateurs standards)
    // =========================================================================

    /**
     * @return L'identifiant primaire numérique de l'utilisateur dans PostgreSQL
     */
    public Integer getId() {
        return id;
    }

    /**
     * @param id L'identifiant primaire à affecter
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * @return L'UUID Keycloak (claim "sub") associé à cet utilisateur
     */
    public String getKeycloakId() {
        return keycloakId;
    }

    /**
     * @param keycloakId L'UUID Keycloak à enregistrer lors de la synchronisation SSO
     */
    public void setKeycloakId(String keycloakId) {
        this.keycloakId = keycloakId;
    }

    /**
     * @return Le nom de famille de l'utilisateur
     */
    public String getNom() {
        return nom;
    }

    /**
     * @param nom Le nom de famille à définir
     */
    public void setNom(String nom) {
        this.nom = nom;
    }

    /**
     * @return Le prénom de l'utilisateur
     */
    public String getPrenom() {
        return prenom;
    }

    /**
     * @param prenom Le prénom à définir
     */
    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    /**
     * @return L'adresse email unique de l'utilisateur
     */
    public String getEmail() {
        return email;
    }

    /**
     * @param email L'adresse email à définir
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * @return Le statut courant du compte (ex: "ACTIF")
     */
    public String getStatut() {
        return statut;
    }

    /**
     * @param statut Le nouveau statut du compte
     */
    public void setStatut(String statut) {
        this.statut = statut;
    }

    /**
     * @return La date de création du compte utilisateur
     */
    public LocalDate getDateCreation() {
        return dateCreation;
    }

    /**
     * @param dateCreation La date de création à enregistrer
     */
    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }

    /**
     * @return L'ensemble (Set) des entités Role associées à cet utilisateur
     */
    public Set<Role> getRoles() {
        return roles;
    }

    /**
     * @param roles L'ensemble des rôles à associer à cet utilisateur
     */
    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

    /**
     * @return L'ensemble (Set) des entités Matiere affectées à cet utilisateur
     */
    public Set<Matiere> getMatieres() {
        return matieres;
    }

    /**
     * @param matieres L'ensemble des matières à affecter à cet utilisateur
     */
    public void setMatieres(Set<Matiere> matieres) {
        this.matieres = matieres;
    }
}