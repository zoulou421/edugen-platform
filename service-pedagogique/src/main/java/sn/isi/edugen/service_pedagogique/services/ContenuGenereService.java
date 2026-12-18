package sn.isi.edugen.service_pedagogique.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.isi.edugen.service_pedagogique.dtos.ContenuGenereResponseDTO;
import sn.isi.edugen.service_pedagogique.entities.ContenuGenere;
import sn.isi.edugen.service_pedagogique.exceptions.BusinessException;
import sn.isi.edugen.service_pedagogique.exceptions.ResourceNotFoundException;
import sn.isi.edugen.service_pedagogique.mappers.ContenuGenereMapper;
import sn.isi.edugen.service_pedagogique.repositories.ContenuGenereRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service métier polymorphique pour consulter et faire évoluer le cycle de vie
 * de l'ensemble des contenus générés ({@code Cours} et {@code Quiz}) :
 * {@code GENERE} -> {@code VALIDE} / {@code REJETE} (F10) -> {@code PUBLIE} (F17).
 */
@Service
@Transactional
public class ContenuGenereService {

    /** Repository JPA polymorphique sur la table mère {@code contenu_genere}. */
    private final ContenuGenereRepository contenuRepository;

    /** Mapper convertissant {@link ContenuGenere} en {@link ContenuGenereResponseDTO}. */
    private final ContenuGenereMapper contenuMapper;

    public ContenuGenereService(ContenuGenereRepository contenuRepository,
                                ContenuGenereMapper contenuMapper) {
        this.contenuRepository = contenuRepository;
        this.contenuMapper = contenuMapper;
    }

    /**
     * Récupère un contenu généré par son identifiant.
     *
     * @param id identifiant du contenu
     * @return DTO générique du contenu
     */
    @Transactional(readOnly = true)
    public ContenuGenereResponseDTO getById(Long id) {
        ContenuGenere entity = contenuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Contenu généré introuvable avec l'ID : " + id));
        return contenuMapper.toResponseDTO(entity);
    }

    /**
     * Liste de manière paginée tous les contenus générés ayant un statut précis.
     *
     * @param statut   statut recherché ({@code GENERE}, {@code VALIDE}, {@code REJETE}, {@code PUBLIE})
     * @param pageable paramètres de pagination
     * @return page de DTOs
     */
    @Transactional(readOnly = true)
    public Page<ContenuGenereResponseDTO> getByStatut(String statut, Pageable pageable) {
        return contenuRepository.findByStatut(statut, pageable)
                .map(contenuMapper::toResponseDTO);
    }

    /**
     * Récupère les contenus d'une matière selon leur statut (ex: {@code PUBLIE} pour les apprenants).
     *
     * @param matiereId identifiant de la matière
     * @param statut    statut du contenu
     * @return liste des DTOs correspondants
     */
    @Transactional(readOnly = true)
    public List<ContenuGenereResponseDTO> getByMatiereAndStatut(Long matiereId, String statut) {
        return contenuRepository.findByMatiereIdAndStatut(matiereId, statut).stream()
                .map(contenuMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupère l'historique paginé des contenus générés pour un utilisateur.
     *
     * @param utilisateurId identifiant de l'utilisateur
     * @param pageable      paramètres de pagination
     * @return page de DTOs
     */
    @Transactional(readOnly = true)
    public Page<ContenuGenereResponseDTO> getByUtilisateur(Long utilisateurId, Pageable pageable) {
        return contenuRepository.findByUtilisateurId(utilisateurId, pageable)
                .map(contenuMapper::toResponseDTO);
    }

    /**
     * Publie officiellement un contenu généré (Fonctionnalité F17).
     * Règle métier : seul un contenu déjà {@code VALIDE} par un enseignant peut être publié.
     *
     * @param id identifiant du contenu à publier
     * @return DTO mis à jour avec le statut {@code PUBLIE} et la date du jour
     */
    public ContenuGenereResponseDTO publier(Long id) {
        ContenuGenere entity = contenuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Contenu généré introuvable avec l'ID : " + id));

        // Vérifie que le contenu a bien été validé pédagogiquement avant publication
        if (!"VALIDE".equals(entity.getStatut())) {
            throw new BusinessException(
                    "Impossible de publier ce contenu : son statut actuel est " + entity.getStatut()
                            + " (statut VALIDE requis).");
        }

        entity.setStatut("PUBLIE");                   // Passe le statut à PUBLIE
        entity.setDatePublication(LocalDate.now());   // Enregistre la date de publication officielle
        return contenuMapper.toResponseDTO(contenuRepository.save(entity));
    }
}