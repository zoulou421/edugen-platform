package sn.isi.edugen.service_utilisateurs.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.isi.edugen.service_utilisateurs.entities.Role;
import java.util.Optional;

/**
 * Interface d'accès aux données (Repository / DAO) pour l'entité JPA Role
 * (table SQL "public.role" dans PostgreSQL).
 *
 * Rôle architectural :
 * 1. Hériter de JpaRepository<Role, Integer> afin de bénéficier automatiquement
 *    de toutes les méthodes standards de persistance CRUD (save, findAll, findById, delete...)
 *    sans écrire d'implémentation manuelle.
 * 2. Fournir une recherche ciblée par libellé métier ("findByLibelle") indispensable
 *    à la résolution des rôles lors de la création de comptes et de la synchronisation
 *    des jetons JWT Keycloak.
 *
 * Note technique :
 * L'annotation @Repository n'est pas obligatoire ici car Spring Data JPA détecte
 * automatiquement toute interface étendant JpaRepository et l'enregistre comme un Bean Spring.
 */
public interface RoleRepository extends JpaRepository<Role, Integer> {

    /**
     * Recherche un rôle en base de données à partir de son libellé unique
     * (ex : "ADMINISTRATEUR", "ENSEIGNANT", "APPRENANT").
     *
     * Mécanisme Spring Data JPA (Query Derivation) :
     * En analysant le nom de la méthode "findByLibelle", Spring génère automatiquement
     * la requête JPQL suivante : "SELECT r FROM Role r WHERE r.libelle = ?1".
     *
     * @param libelle Le nom exact du rôle recherché (correspond à la colonne unique "libelle")
     * @return Un Optional contenant l'entité Role si elle existe en base, ou Optional.empty() sinon
     *         (permettant à UtilisateurService d'enchaîner avec .orElseGet(...) pour créer le rôle à la volée)
     */
    Optional<Role> findByLibelle(String libelle);
}