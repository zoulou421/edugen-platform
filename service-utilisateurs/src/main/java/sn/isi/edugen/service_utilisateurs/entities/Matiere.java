package sn.isi.edugen.service_utilisateurs.entities;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entité JPA représentant une matière ou unité d'enseignement dans la plateforme EduGen
 * (mappée sur la table PostgreSQL "public.matiere").
 *
 * Rôle architectural :
 * 1. Matérialiser le référentiel pédagogique des cours disponibles dans l'établissement
 *    (ex : "Architecture Microservices", "Traitement Automatique du Langage").
 * 2. Permettre l'association Many-to-Many entre les enseignants (Utilisateur) et les matières
 *    qu'ils dispensent via la table de jointure "utilisateur_matiere".
 * 3. Fournir le contexte disciplinaire qui servira ensuite à cloisonner l'accès aux ressources
 *    pédagogiques et aux générateurs IA (Générateur de quiz, résumés, plans de cours).
 */
@Entity // Indique à Hibernate que cette classe correspond à une table relationnelle
@Table(name = "matiere") // Nom exact de la table dans le schéma PostgreSQL "edugen_db"
public class Matiere {

    /**
     * Identifiant primaire auto-incrémenté (SERIAL / IDENTITY dans PostgreSQL).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Intitulé complet et lisible de la matière affiché dans l'interface utilisateur.
     */
    @Column(nullable = false, length = 150)
    private String intitule;

    /**
     * Description détaillée du programme ou des objectifs pédagogiques de la matière.
     * Mappée sur le type SQL TEXT pour autoriser un contenu long sans limite de 255 caractères.
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Constructeur sans argument obligatoire pour l'instanciation dynamique par Hibernate / JPA.
     */
    public Matiere() {
    }

    /**
     * Constructeur métier complet permettant d'initialiser rapidement une nouvelle matière.
     *
     * @param intitule    Intitulé complet de la matière
     * @param description Description pédagogique détaillée
     */
    public Matiere(String intitule, String description) {
        this.intitule = intitule;
        this.description = description;
    }

    // =========================================================================
    // ACCESSEURS (GETTERS & SETTERS)
    // =========================================================================

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getIntitule() {
        return intitule;
    }

    public void setIntitule(String intitule) {
        this.intitule = intitule;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // =========================================================================
    // CONTRAT EQUALS & HASHCODE (INDISPENSABLE POUR LES COLLECTIONS SET<MATIERE>)
    // =========================================================================

    /**
     * Deux entités Matiere sont considérées métier-identiques si elles partagent le même "intitule".
     * Cela garantit le bon fonctionnement de Set<Matiere> dans l'entité Utilisateur (évite les doublons
     * d'affectation même avant que l'entité n'ait reçu son ID généré par PostgreSQL).
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Matiere matiere)) return false;
        return Objects.equals(intitule, matiere.intitule);
    }

    @Override
    public int hashCode() {
        return Objects.hash(intitule);
    }
}