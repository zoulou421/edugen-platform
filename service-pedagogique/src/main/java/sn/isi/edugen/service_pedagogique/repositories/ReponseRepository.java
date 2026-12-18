package sn.isi.edugen.service_pedagogique.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.isi.edugen.service_pedagogique.entities.Reponse;

import java.util.List;

/**
 * Interface d'accès aux données (Spring Data JPA) pour l'entité {@link Reponse}.
 * <p>
 * Correspond à la table {@code reponse} (Tableau 26, Figure 10)[cite: 1].
 * </p>
 */
@Repository // Composant Spring Data JPA
public interface ReponseRepository extends JpaRepository<Reponse, Long> {

    /**
     * Récupère toutes les propositions de réponse associées à une question donnée.
     *
     * @param questionId identifiant de la question
     * @return liste des options de réponse
     */
    List<Reponse> findByQuestionId(Long questionId);
}