package sn.isi.edugen.service_pedagogique.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.isi.edugen.service_pedagogique.entities.ContenuGenere;

import java.util.List;

/**
 * Interface d'accès aux données (Spring Data JPA) pour la classe abstraite {@link ContenuGenere}.
 * <p>
 * Permet d'interroger de façon polymorphique l'ensemble des contenus générés (cours et quiz)
 * tout au long de leur cycle de vie : {@code GENERE} -> {@code VALIDE} / {@code REJETE} (F10)
 * -> {@code PUBLIE} (F17) -> consultable par les apprenants (F11).
 * </p>
 */
@Repository // Composant Spring Data JPA
public interface ContenuGenereRepository extends JpaRepository<ContenuGenere, Long> {

    /**
     * Récupère tous les contenus générés ayant un statut précis (GENERE, VALIDE, REJETE, PUBLIE).
     *
     * @param statut   statut recherché dans le workflow
     * @param pageable paramètres de pagination et de tri
     * @return page des contenus correspondants
     */
    Page<ContenuGenere> findByStatut(String statut, Pageable pageable);

    /**
     * Récupère les contenus d'une matière selon leur statut (ex: PUBLIE pour un apprenant).
     * Garantit le respect du périmètre d'accès documentaire (CQ4 / F11 / F16).
     *
     * @param matiereId identifiant de la matière
     * @param statut    statut du contenu
     * @return liste des contenus correspondants
     */
    List<ContenuGenere> findByMatiereIdAndStatut(Long matiereId, String statut);

    /**
     * Récupère tous les contenus demandés par un utilisateur donné (historique personnel).
     *
     * @param utilisateurId identifiant de l'utilisateur demandeur
     * @param pageable      paramètres de pagination
     * @return page des contenus générés pour cet utilisateur
     */
    Page<ContenuGenere> findByUtilisateurId(Long utilisateurId, Pageable pageable);
}