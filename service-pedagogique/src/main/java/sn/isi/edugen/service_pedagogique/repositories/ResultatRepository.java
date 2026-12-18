package sn.isi.edugen.service_pedagogique.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.isi.edugen.service_pedagogique.entities.Resultat;

import java.util.List;

/**
 * Interface d'accès aux données (Spring Data JPA) pour l'entité {@link Resultat}.
 * <p>
 * Correspond à la table {@code resultat} (Tableau 26, Figure 10) et supporte
 * la fonctionnalité F12 (enregistrement et consultation des résultats d'évaluation)[cite: 1].
 * </p>
 */
@Repository // Composant Spring Data JPA
public interface ResultatRepository extends JpaRepository<Resultat, Long> {

    /**
     * Récupère les résultats d'un apprenant, triés du plus récent au plus ancien.
     *
     * @param utilisateurId identifiant de l'apprenant
     * @param pageable      paramètres de pagination
     * @return page des résultats
     */
    Page<Resultat> findByUtilisateurIdOrderByDateRealisationDesc(Long utilisateurId, Pageable pageable);

    /**
     * Récupère toutes les tentatives d'un apprenant sur un quiz précis.
     *
     * @param utilisateurId identifiant de l'apprenant
     * @param quizId        identifiant du quiz
     * @return liste des résultats pour ce couple (apprenant, quiz)
     */
    List<Resultat> findByUtilisateurIdAndQuizId(Long utilisateurId, Long quizId);

    /**
     * Récupère tous les résultats enregistrés pour un quiz donné.
     *
     * @param quizId identifiant du quiz
     * @return liste des résultats
     */
    List<Resultat> findByQuizId(Long quizId);
}