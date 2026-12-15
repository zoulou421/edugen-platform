package sn.isi.edugen.service_utilisateurs.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.isi.edugen.service_utilisateurs.entities.Utilisateur;
import java.util.Optional;

/**
 * Interface d'accès aux données (Repository / DAO) pour l'entité JPA Utilisateur
 * (table SQL "public.utilisateur" dans PostgreSQL).
 *
 * Rôle architectural :
 * 1. Fournir toutes les opérations standards de persistance CRUD héritées de
 *    JpaRepository<Utilisateur, Integer> (save, findById, findAll, deleteById, existsById...).
 * 2. Définir des requêtes métier dérivées par convention de nommage (Spring Data JPA Query Derivation)
 *    pour la corrélation SSO avec Keycloak ("findByKeycloakId") et le contrôle d'unicité
 *    des adresses électroniques ("findByEmail", "existsByEmail").
 *
 * Note technique :
 * Spring Data JPA génère automatiquement l'implémentation concrète de cette interface
 * au démarrage de l'application sous forme de Proxy dynamique injectable dans UtilisateurService.
 */
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Integer> {

    /**
     * Recherche un utilisateur en base de données à partir de son adresse email unique.
     *
     * Cas d'utilisation dans UtilisateurService :
     * - Réconcilier un compte pré-enregistré par un administrateur lors de la première connexion JWT.
     * - Vérifier lors d'une modification (PUT) que le nouvel email saisi n'est pas déjà attribué
     *   à un autre utilisateur (via .filter(existant -> !existant.getId().equals(id))).
     *
     * Requête SQL générée : SELECT * FROM utilisateur WHERE email = ?
     *
     * @param email L'adresse email exacte recherchée
     * @return Un Optional contenant l'entité Utilisateur si trouvée, ou Optional.empty() sinon
     */
    Optional<Utilisateur> findByEmail(String email);

    /**
     * Recherche un utilisateur en base de données à partir de son identifiant unique Keycloak
     * (correspondant au claim "sub" UUID du jeton JWT).
     *
     * Cas d'utilisation dans UtilisateurService :
     * - Méthode principale utilisée par "synchroniserDepuisJwt(Jwt jwt)" lorsqu'un utilisateur
     *   authentifié appelle l'endpoint GET /api/v1/utilisateurs/me.
     *
     * Requête SQL générée : SELECT * FROM utilisateur WHERE keycloak_id = ?
     *
     * @param keycloakId L'identifiant UUID unique provenant du serveur d'autorisation Keycloak
     * @return Un Optional contenant l'entité Utilisateur liée à ce compte SSO, ou Optional.empty() sinon
     */
    Optional<Utilisateur> findByKeycloakId(String keycloakId);

    /**
     * Vérifie de manière optimisée si une adresse email est déjà enregistrée en base de données,
     * sans avoir à charger l'objet Utilisateur complet ni ses relations (rôles).
     *
     * Cas d'utilisation dans UtilisateurService :
     * - Contrôle préalable lors de la création manuelle d'un utilisateur ("creer") afin de lever
     *   une DuplicateResourceException (HTTP 409 Conflict) en cas de doublon.
     *
     * Requête SQL générée : SELECT count(u.id) > 0 FROM utilisateur u WHERE u.email = ?
     *
     * @param email L'adresse email à vérifier
     * @return true si un compte utilise déjà cette adresse email, false dans le cas contraire
     */
    boolean existsByEmail(String email);
}