package sn.isi.edugen.service_pedagogique.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.isi.edugen.service_pedagogique.entities.ReponseApprenant;

import java.util.List;

/**
 * Interface d'accès aux données (Spring Data JPA) pour l'entité {@link ReponseApprenant}.
 * <p>
 * Correspond à la table {@code reponse_apprenant} (Tableau 26, Figure 10)[cite: 1].
 * </p>
 */
@Repository // Composant Spring Data JPA
public interface ReponseApprenantRepository extends JpaRepository<ReponseApprenant, Long> {

    /**
     * Récupère toutes les réponses soumises par l'apprenant pour un résultat donné.
     *
     * @param resultatId identifiant du résultat global
     * @return liste des réponses détaillées
     */
    List<ReponseApprenant> findByResultatId(Long resultatId);
}