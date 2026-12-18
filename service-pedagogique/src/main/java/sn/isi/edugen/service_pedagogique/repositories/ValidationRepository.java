package sn.isi.edugen.service_pedagogique.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.isi.edugen.service_pedagogique.entities.Validation;

import java.util.List;

/**
 * Interface d'accès aux données (Spring Data JPA) pour l'entité {@link Validation}.
 * <p>
 * Correspond à la table {@code validation} (Tableau 26, Figure 10) et supporte
 * la fonctionnalité F10 (validation pédagogique par l'enseignant)[cite: 1].
 * </p>
 */
@Repository // Composant Spring Data JPA
public interface ValidationRepository extends JpaRepository<Validation, Long> {

    /**
     * Récupère l'historique des validations d'un contenu généré, trié de la plus récente à la plus ancienne.
     *
     * @param contenuGenereId identifiant du contenu généré
     * @return liste des validations associées
     */
    List<Validation> findByContenuGenereIdOrderByDateValidationDesc(Long contenuGenereId);

    /**
     * Récupère toutes les validations réalisées par un enseignant donné.
     *
     * @param utilisateurId identifiant de l'enseignant validateur
     * @return liste des validations effectuées
     */
    List<Validation> findByUtilisateurId(Long utilisateurId);
}