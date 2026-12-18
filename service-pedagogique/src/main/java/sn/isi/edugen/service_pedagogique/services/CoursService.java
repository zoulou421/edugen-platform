package sn.isi.edugen.service_pedagogique.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.isi.edugen.service_pedagogique.dtos.CoursDTO;
import sn.isi.edugen.service_pedagogique.entities.Cours;
import sn.isi.edugen.service_pedagogique.exceptions.ResourceNotFoundException;
import sn.isi.edugen.service_pedagogique.mappers.CoursMapper;
import sn.isi.edugen.service_pedagogique.repositories.CoursRepository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service métier dédié à la gestion des cours générés par l'IA (F8, F11).
 */
@Service
@Transactional
public class CoursService {

    /** Repository JPA pour l'entité {@link Cours}. */
    private final CoursRepository coursRepository;

    /** Mapper bidirectionnel {@link Cours} <-> {@link CoursDTO}. */
    private final CoursMapper coursMapper;

    public CoursService(CoursRepository coursRepository, CoursMapper coursMapper) {
        this.coursRepository = coursRepository;
        this.coursMapper = coursMapper;
    }

    /**
     * Enregistre un nouveau cours généré.
     *
     * @param dto données du cours
     * @return DTO du cours enregistré
     */
    public CoursDTO create(CoursDTO dto) {
        Cours entity = coursMapper.toEntity(dto); // DTO -> Entité
        Cours saved = coursRepository.save(entity); // Sauvegarde en base
        return coursMapper.toDTO(saved);            // Entité -> DTO
    }

    /**
     * Récupère un cours par son identifiant.
     *
     * @param id identifiant du cours
     * @return DTO du cours
     */
    @Transactional(readOnly = true)
    public CoursDTO getById(Long id) {
        Cours entity = coursRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cours introuvable avec l'ID : " + id));
        return coursMapper.toDTO(entity);
    }

    /**
     * Liste tous les cours de manière paginée.
     *
     * @param pageable paramètres de pagination
     * @return page de DTOs
     */
    @Transactional(readOnly = true)
    public Page<CoursDTO> getAll(Pageable pageable) {
        return coursRepository.findAll(pageable)
                .map(coursMapper::toDTO);
    }

    /**
     * Récupère tous les cours associés à une matière.
     *
     * @param matiereId identifiant de la matière
     * @return liste des DTOs de cours
     */
    @Transactional(readOnly = true)
    public List<CoursDTO> getByMatiereId(Long matiereId) {
        return coursRepository.findByMatiereId(matiereId).stream()
                .map(coursMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupère de manière paginée les cours d'une matière selon leur statut (ex: {@code PUBLIE}).
     *
     * @param matiereId identifiant de la matière
     * @param statut    statut du cours
     * @param pageable  paramètres de pagination
     * @return page de DTOs
     */
    @Transactional(readOnly = true)
    public Page<CoursDTO> getByMatiereAndStatut(Long matiereId, String statut, Pageable pageable) {
        return coursRepository.findByMatiereIdAndStatut(matiereId, statut, pageable)
                .map(coursMapper::toDTO);
    }

    /**
     * Met à jour un cours existant.
     *
     * @param id  identifiant du cours
     * @param dto nouvelles données
     * @return DTO mis à jour
     */
    public CoursDTO update(Long id, CoursDTO dto) {
        Cours existing = coursRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cours introuvable avec l'ID : " + id));

        existing.setTitre(dto.getTitre());       // Met à jour le titre
        existing.setConsigne(dto.getConsigne()); // Met à jour la consigne
        existing.setContenu(dto.getContenu());   // Met à jour le contenu pédagogique
        existing.setNiveau(dto.getNiveau());     // Met à jour le niveau académique
        return coursMapper.toDTO(coursRepository.save(existing));
    }

    /**
     * Supprime un cours par son identifiant.
     *
     * @param id identifiant du cours à supprimer
     */
    public void delete(Long id) {
        if (!coursRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cours introuvable avec l'ID : " + id);
        }
        coursRepository.deleteById(id);
    }
}