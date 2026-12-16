package sn.isi.edugen.service_tracabilite.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.isi.edugen.service_tracabilite.entities.Historique;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Couche d'accès aux données (Repository Spring Data JPA) pour l'entité {@link Historique}.
 *
 * Rôle architectural :
 * 1. Hériter automatiquement des opérations CRUD standards (save, findById, count, etc.)
 *    fournies par {@link JpaRepository}.
 * 2. Déclarer des requêtes dérivées (Query Methods) générées automatiquement par Spring Data
 *    à partir du nom des méthodes pour l'exploration du journal d'audit (F13, F14).
 */
@Repository // Indique à Spring que cette interface est un composant d'accès aux données (DAO)
public interface HistoriqueRepository extends JpaRepository<Historique, Integer> {

    /**
     * Récupère toutes les entrées du journal d'audit sous forme paginée,
     * classées de la plus récente à la plus ancienne (ordre antéchronologique).
     *
     * @param pageable Objet encapsulant le numéro de page et la taille demandée
     * @return Une page ({@link Page}) d'entités {@link Historique}
     */
    Page<Historique> findAllByOrderByDateHeureDesc(Pageable pageable);

    /**
     * Recherche toutes les traces d'audit rattachées à un utilisateur précis,
     * triées de la plus récente à la plus ancienne.
     *
     * @param utilisateurId Identifiant primaire de l'utilisateur dans PostgreSQL
     * @return Liste des événements liés à cet utilisateur
     */
    List<Historique> findByUtilisateurIdOrderByDateHeureDesc(Integer utilisateurId);

    /**
     * Filtre les traces d'audit selon le code d'action (insensible à la casse),
     * triées de la plus récente à la plus ancienne.
     *
     * @param action Code de l'action recherchée (ex : "CREATION_UTILISATEUR")
     * @return Liste des traces correspondant à cette action
     */
    List<Historique> findByActionIgnoreCaseOrderByDateHeureDesc(String action);

    /**
     * Recherche toutes les traces d'audit survenues entre deux dates/heures données (bornes incluses).
     *
     * @param debut Borne temporelle de début
     * @param fin   Borne temporelle de fin
     * @return Liste des traces comprises dans cet intervalle, triées par date décroissante
     */
    List<Historique> findByDateHeureBetweenOrderByDateHeureDesc(LocalDateTime debut, LocalDateTime fin);
}