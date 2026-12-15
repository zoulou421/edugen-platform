package sn.isi.edugen.service_utilisateurs.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.isi.edugen.service_utilisateurs.entities.Matiere;

import java.util.Optional;

/**
 * Interface d'accès aux données (Repository / DAO) pour l'entité JPA Matiere
 * (mappée sur la table SQL "public.matiere" dans PostgreSQL).
 *
 * Rôle architectural :
 * 1. Hériter de JpaRepository<Matiere, Integer> afin de disposer automatiquement de toutes
 *    les méthodes standard d'accès aux données (findById, findAll, save, deleteById, count...)
 *    générées dynamiquement au démarrage par Spring Data JPA sans avoir à écrire de SQL manuel.
 * 2. Fournir des méthodes de recherche métier dédiées au référentiel pédagogique (comme la
 *    recherche par intitulé "findByIntitule") afin d'alimenter les affectations enseignants.
 */
public interface MatiereRepository extends JpaRepository<Matiere, Integer> {

    /**
     * Recherche une matière dans PostgreSQL à partir de son intitulé complet
     * (ex : "Architecture Microservices", "Mathématiques Appliquées").
     *
     * Mécanisme Spring Data JPA (Query Derivation) :
     * En analysant le nom de la méthode "findByIntitule", Spring Data JPA génère automatiquement
     * la requête JPQL correspondante : "SELECT m FROM Matiere m WHERE m.intitule = :intitule".
     *
     * @param intitule L'intitulé de la matière recherchée
     * @return Un conteneur Optional<Matiere> renfermant la matière trouvée, ou Optional.empty()
     *         si aucun enregistrement ne correspond en base (évite les NullPointerException)
     */
    Optional<Matiere> findByIntitule(String intitule);

    /**
     * Vérifie de manière optimisée (requête SQL COUNT / EXISTS) si une matière portant
     * cet intitulé existe déjà dans le référentiel.
     *
     * @param intitule L'intitulé de matière à contrôler
     * @return true si l'intitulé existe déjà en base, false sinon
     */
    boolean existsByIntitule(String intitule);
}