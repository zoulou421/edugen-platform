package sn.isi.edugen.service_utilisateurs.entities;

import jakarta.persistence.*;

/**
 * Entité JPA représentant un rôle métier dans le système EduGen
 * (ex : ADMINISTRATEUR, ENSEIGNANT, APPRENANT).
 *
 * Rôle architectural :
 * Cette classe mappe la table relationnelle "public.role" de PostgreSQL.
 * Elle est associée à l'entité Utilisateur via une relation Plusieurs-à-Plusieurs
 * (matérialisée en base par la table de jointure "utilisateur_role").
 */
@Entity // Indique à JPA/Hibernate que cette classe Java est persistante et correspond à une table en base
@Table(name = "role") // Spécifie explicitement le nom exact de la table SQL dans PostgreSQL ("role")
public class Role {

    /**
     * Identifiant unique (clé primaire) du rôle en base de données.
     *
     * @Id : Désigne cet attribut comme la clé primaire de la table.
     * @GeneratedValue(strategy = GenerationType.IDENTITY) : Délègue la génération automatique
     * de l'identifiant à la séquence auto-incrémentée de PostgreSQL (role_id_seq / SERIAL).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Nom métier unique du rôle (ex : "ADMINISTRATEUR", "ENSEIGNANT", "APPRENANT").
     *
     * @Column : Configure les contraintes de la colonne SQL :
     * - name = "libelle" : nom exact de la colonne dans PostgreSQL.
     * - length = 50 : taille maximale VARCHAR(50).
     * - nullable = false : contrainte NOT NULL (un rôle doit obligatoirement avoir un libellé).
     * - unique = true : contrainte UNIQUE empêchant la création de deux rôles portant le même nom.
     */
    @Column(name = "libelle", length = 50, nullable = false, unique = true)
    private String libelle;

    /**
     * Constructeur par défaut sans argument.
     * OBLIGATOIRE pour JPA/Hibernate afin qu'il puisse instancier dynamiquement
     * l'entité par réflexion lors de la lecture des lignes depuis PostgreSQL.
     */
    public Role() {
    }

    /**
     * Constructeur utilitaire permettant de créer facilement un nouveau rôle en mémoire
     * à partir de son libellé avant de le sauvegarder via RoleRepository.
     *
     * @param libelle Le nom du rôle métier (ex : "ENSEIGNANT")
     */
    public Role(String libelle) {
        this.libelle = libelle;
    }

    // =========================================================================
    // GETTERS ET SETTERS (Accesseurs et Mutateurs)
    // Nécessaires pour permettre à Hibernate, aux Mappers et aux Services
    // de lire et modifier l'état de l'entité.
    // =========================================================================

    /**
     * Retourne l'identifiant primaire du rôle.
     * @return L'ID entier du rôle en base (null tant que l'entité n'est pas persistée)
     */
    public Integer getId() {
        return id;
    }

    /**
     * Définit l'identifiant primaire du rôle.
     * @param id L'identifiant numérique attribué par PostgreSQL
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Retourne le libellé métier du rôle.
     * @return La chaîne de caractères représentant le rôle (ex : "ADMINISTRATEUR")
     */
    public String getLibelle() {
        return libelle;
    }

    /**
     * Modifie le libellé métier du rôle.
     * @param libelle Le nouveau libellé du rôle
     */
    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }
}