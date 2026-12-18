package sn.isi.edugen.service_pedagogique.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.isi.edugen.service_pedagogique.entities.RessourcePedagogique;

import java.util.List;

/**
 * Interface d'accès aux données (Spring Data JPA) pour l'entité {@link RessourcePedagogique}.
 * <p>
 * Correspond à la table {@code ressource_pedagogique} du mémoire (Tableau 26, Figure 10)
 * et couvre la fonctionnalité F3 (ajout, classement, mise à jour, suppression des ressources)
 * ainsi que le suivi du statut d'indexation par le service RAG (F4).
 * </p>
 */
@Repository // Déclare cette interface comme composant Spring de la couche persistance (DAO)
public interface RessourcePedagogiqueRepository extends JpaRepository<RessourcePedagogique, Long> {

    /**
     * Récupère toutes les ressources pédagogiques rattachées à une matière donnée.
     *
     * @param matiereId identifiant de la matière (référence logique vers service-utilisateurs)
     * @return liste des ressources associées à cette matière
     */
    List<RessourcePedagogique> findByMatiereId(Long matiereId);

    /**
     * Récupère de manière paginée les ressources pédagogiques d'une matière.
     *
     * @param matiereId identifiant de la matière
     * @param pageable  paramètres de pagination et de tri (page, size, sort)
     * @return page contenant les ressources trouvées
     */
    Page<RessourcePedagogique> findByMatiereId(Long matiereId, Pageable pageable);

    /**
     * Filtre les ressources selon leur statut d'indexation RAG (ex: EN_ATTENTE, INDEXEE, ERREUR).
     *
     * @param statutIndexation statut d'indexation recherché
     * @return liste des ressources correspondant à ce statut
     */
    List<RessourcePedagogique> findByStatutIndexation(String statutIndexation);

    /**
     * Recherche les ressources dont le titre contient un mot-clé (insensible à la casse).
     *
     * @param titre    mot-clé recherché dans le titre
     * @param pageable paramètres de pagination
     * @return page des ressources correspondantes
     */
    Page<RessourcePedagogique> findByTitreContainingIgnoreCase(String titre, Pageable pageable);
}