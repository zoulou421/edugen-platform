package sn.isi.edugen.service_pedagogique.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.isi.edugen.service_pedagogique.dtos.ReponseDTO;
import sn.isi.edugen.service_pedagogique.entities.Question;
import sn.isi.edugen.service_pedagogique.entities.Reponse;
import sn.isi.edugen.service_pedagogique.exceptions.ResourceNotFoundException;
import sn.isi.edugen.service_pedagogique.mappers.ReponseMapper;
import sn.isi.edugen.service_pedagogique.repositories.QuestionRepository;
import sn.isi.edugen.service_pedagogique.repositories.ReponseRepository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service métier dédié à la gestion des options de réponse associées à une question de quiz.
 */
@Service
@Transactional
public class ReponseService {

    /** Repository JPA pour la table {@code reponse}. */
    private final ReponseRepository reponseRepository;

    /** Repository JPA pour rattacher une réponse à sa {@link Question} parente. */
    private final QuestionRepository questionRepository;

    /** Mapper bidirectionnel {@link Reponse} <-> {@link ReponseDTO}. */
    private final ReponseMapper reponseMapper;

    public ReponseService(ReponseRepository reponseRepository,
                          QuestionRepository questionRepository,
                          ReponseMapper reponseMapper) {
        this.reponseRepository = reponseRepository;
        this.questionRepository = questionRepository;
        this.reponseMapper = reponseMapper;
    }

    /**
     * Ajoute une nouvelle proposition de réponse à une question existante.
     *
     * @param questionId identifiant de la question parente
     * @param dto        données de la réponse
     * @return DTO de la réponse créée
     */
    public ReponseDTO create(Long questionId, ReponseDTO dto) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Question introuvable avec l'ID : " + questionId));

        Reponse entity = reponseMapper.toEntity(dto); // Conversion DTO -> Entité
        entity.setQuestion(question);                 // Rattache à la question parente
        return reponseMapper.toDTO(reponseRepository.save(entity));
    }

    /**
     * Récupère une réponse par son identifiant.
     *
     * @param id identifiant unique de la réponse
     * @return DTO correspondant
     */
    @Transactional(readOnly = true)
    public ReponseDTO getById(Long id) {
        Reponse entity = reponseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Réponse introuvable avec l'ID : " + id));
        return reponseMapper.toDTO(entity);
    }

    /**
     * Récupère toutes les propositions de réponse rattachées à une question.
     *
     * @param questionId identifiant de la question
     * @return liste des DTOs de réponses
     */
    @Transactional(readOnly = true)
    public List<ReponseDTO> getByQuestionId(Long questionId) {
        return reponseRepository.findByQuestionId(questionId).stream()
                .map(reponseMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Met à jour une proposition de réponse existante.
     *
     * @param id  identifiant de la réponse à modifier
     * @param dto nouvelles données
     * @return DTO mis à jour
     */
    public ReponseDTO update(Long id, ReponseDTO dto) {
        Reponse existing = reponseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Réponse introuvable avec l'ID : " + id));

        existing.setTexte(dto.getTexte());             // Met à jour le libellé
        existing.setEstCorrecte(dto.getEstCorrecte()); // Met à jour l'indicateur de bonne réponse
        return reponseMapper.toDTO(reponseRepository.save(existing));
    }

    /**
     * Supprime une proposition de réponse par son identifiant.
     *
     * @param id identifiant de la réponse à supprimer
     */
    public void delete(Long id) {
        if (!reponseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Réponse introuvable avec l'ID : " + id);
        }
        reponseRepository.deleteById(id);
    }
}