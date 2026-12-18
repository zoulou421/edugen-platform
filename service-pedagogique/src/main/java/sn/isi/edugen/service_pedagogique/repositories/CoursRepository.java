package sn.isi.edugen.service_pedagogique.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.isi.edugen.service_pedagogique.entities.Cours;

import java.util.List;

/**
 * Interface d'accès aux données (Spring Data JPA) pour l'entité {@link Cours}.
 * <p>
 * Correspond à la table {@code cours} (Tableau 26, Figure 10).
 * </p>
 */
@Repository // Composant Spring Data JPA
public interface CoursRepository extends JpaRepository<Cours, Long> {

    /**
     * Récupère tous les cours générés pour une matière donnée.
     *
     * @param matiereId identifiant de la matière
     * @return liste des cours de cette matière
     */
    List<Cours> findByMatiereId(Long matiereId);

    /**
     * Récupère de manière paginée les cours d'une matière selon leur statut (ex: PUBLIE).
     *
     * @param matiereId identifiant de la matière
     * @param statut    statut du cours
     * @param pageable  paramètres de pagination
     * @return page de cours
     */
    Page<Cours> findByMatiereIdAndStatut(Long matiereId, String statut, Pageable pageable);
}