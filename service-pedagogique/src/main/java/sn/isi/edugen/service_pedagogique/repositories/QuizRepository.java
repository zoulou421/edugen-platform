package sn.isi.edugen.service_pedagogique.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.isi.edugen.service_pedagogique.entities.Quiz;

import java.util.List;

/**
 * Interface d'accès aux données (Spring Data JPA) pour l'entité {@link Quiz}.
 * <p>
 * Correspond à la table {@code quiz} (Tableau 26, Figure 10)[cite: 1].
 * </p>
 */
@Repository // Composant Spring Data JPA
public interface QuizRepository extends JpaRepository<Quiz, Long> {

    /**
     * Récupère tous les quiz rattachés à une matière donnée.
     *
     * @param matiereId identifiant de la matière
     * @return liste des quiz
     */
    List<Quiz> findByMatiereId(Long matiereId);

    /**
     * Récupère de manière paginée les quiz d'une matière selon leur statut.
     *
     * @param matiereId identifiant de la matière
     * @param statut    statut du quiz
     * @param pageable  paramètres de pagination
     * @return page de quiz
     */
    Page<Quiz> findByMatiereIdAndStatut(Long matiereId, String statut, Pageable pageable);
}