package sn.isi.edugen.service_pedagogique.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.isi.edugen.service_pedagogique.entities.Question;

import java.util.List;

/**
 * Interface d'accès aux données (Spring Data JPA) pour l'entité {@link Question}.
 * <p>
 * Correspond à la table {@code question} (Tableau 26, Figure 10)[cite: 1].
 * </p>
 */
@Repository // Composant Spring Data JPA
public interface QuestionRepository extends JpaRepository<Question, Long> {

    /**
     * Récupère toutes les questions d'un quiz, triées selon leur ordre d'affichage.
     *
     * @param quizId identifiant du quiz
     * @return liste ordonnée des questions
     */
    List<Question> findByQuizIdOrderByOrdreAsc(Long quizId);
}