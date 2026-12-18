package sn.isi.edugen.service_pedagogique.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.isi.edugen.service_pedagogique.dtos.QuizDTO;
import sn.isi.edugen.service_pedagogique.entities.Quiz;
import sn.isi.edugen.service_pedagogique.exceptions.ResourceNotFoundException;
import sn.isi.edugen.service_pedagogique.mappers.QuizMapper;
import sn.isi.edugen.service_pedagogique.repositories.QuizRepository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service métier dédié à la gestion des quiz et évaluations (F9, F12).
 */
@Service
@Transactional
public class QuizService {

    /** Repository JPA pour l'entité {@link Quiz}. */
    private final QuizRepository quizRepository;

    /** Mapper bidirectionnel {@link Quiz} <-> {@link QuizDTO}. */
    private final QuizMapper quizMapper;

    public QuizService(QuizRepository quizRepository, QuizMapper quizMapper) {
        this.quizRepository = quizRepository;
        this.quizMapper = quizMapper;
    }

    /**
     * Enregistre un nouveau quiz (avec ses questions et réponses en cascade).
     *
     * @param dto données du quiz
     * @return DTO du quiz sauvegardé
     */
    public QuizDTO create(QuizDTO dto) {
        Quiz entity = quizMapper.toEntity(dto); // DTO -> Entité (liaisons questions/réponses incluses)
        Quiz saved = quizRepository.save(entity);
        return quizMapper.toDTO(saved);
    }

    /**
     * Récupère un quiz par son identifiant (incluant ses questions et propositions).
     *
     * @param id identifiant du quiz
     * @return DTO complet du quiz
     */
    @Transactional(readOnly = true)
    public QuizDTO getById(Long id) {
        Quiz entity = quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Quiz introuvable avec l'ID : " + id));
        return quizMapper.toDTO(entity);
    }

    /**
     * Liste tous les quiz de manière paginée.
     *
     * @param pageable paramètres de pagination
     * @return page de DTOs
     */
    @Transactional(readOnly = true)
    public Page<QuizDTO> getAll(Pageable pageable) {
        return quizRepository.findAll(pageable)
                .map(quizMapper::toDTO);
    }

    /**
     * Récupère tous les quiz associés à une matière.
     *
     * @param matiereId identifiant de la matière
     * @return liste des DTOs de quiz
     */
    @Transactional(readOnly = true)
    public List<QuizDTO> getByMatiereId(Long matiereId) {
        return quizRepository.findByMatiereId(matiereId).stream()
                .map(quizMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupère de manière paginée les quiz d'une matière selon leur statut.
     *
     * @param matiereId identifiant de la matière
     * @param statut    statut du quiz
     * @param pageable  paramètres de pagination
     * @return page de DTOs
     */
    @Transactional(readOnly = true)
    public Page<QuizDTO> getByMatiereAndStatut(Long matiereId, String statut, Pageable pageable) {
        return quizRepository.findByMatiereIdAndStatut(matiereId, statut, pageable)
                .map(quizMapper::toDTO);
    }

    /**
     * Supprime un quiz par son identifiant.
     *
     * @param id identifiant du quiz à supprimer
     */
    public void delete(Long id) {
        if (!quizRepository.existsById(id)) {
            throw new ResourceNotFoundException("Quiz introuvable avec l'ID : " + id);
        }
        quizRepository.deleteById(id);
    }
}