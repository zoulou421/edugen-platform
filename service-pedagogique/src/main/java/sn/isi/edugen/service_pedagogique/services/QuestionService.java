package sn.isi.edugen.service_pedagogique.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.isi.edugen.service_pedagogique.dtos.QuestionDTO;
import sn.isi.edugen.service_pedagogique.entities.Question;
import sn.isi.edugen.service_pedagogique.entities.Quiz;
import sn.isi.edugen.service_pedagogique.exceptions.ResourceNotFoundException;
import sn.isi.edugen.service_pedagogique.mappers.QuestionMapper;
import sn.isi.edugen.service_pedagogique.repositories.QuestionRepository;
import sn.isi.edugen.service_pedagogique.repositories.QuizRepository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service métier dédié à la gestion des questions composant un quiz.
 * <p>
 * Ne manipule que des {@link QuestionDTO} en entrée et en sortie afin de ne jamais
 * exposer directement l'entité JPA {@link Question}.
 * </p>
 */
@Service // Composant Spring de la couche métier
@Transactional // Exécute chaque méthode dans une transaction PostgreSQL
public class QuestionService {

    /** Repository JPA pour la table {@code question}. */
    private final QuestionRepository questionRepository;

    /** Repository JPA pour rattacher une question à son {@link Quiz} parent. */
    private final QuizRepository quizRepository;

    /** Mapper bidirectionnel {@link Question} <-> {@link QuestionDTO}. */
    private final QuestionMapper questionMapper;

    /**
     * Injection par constructeur des dépendances requises.
     *
     * @param questionRepository repository des questions
     * @param quizRepository     repository des quiz
     * @param questionMapper     mapper entité <-> DTO
     */
    public QuestionService(QuestionRepository questionRepository,
                           QuizRepository quizRepository,
                           QuestionMapper questionMapper) {
        this.questionRepository = questionRepository;
        this.quizRepository = quizRepository;
        this.questionMapper = questionMapper;
    }

    /**
     * Ajoute une nouvelle question (avec ses propositions de réponses éventuelles) à un quiz existant.
     *
     * @param quizId identifiant du quiz parent
     * @param dto    données de la question à créer
     * @return DTO de la question sauvegardée
     */
    public QuestionDTO create(Long quizId, QuestionDTO dto) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Quiz introuvable avec l'ID : " + quizId));

        Question entity = questionMapper.toEntity(dto); // Conversion DTO -> Entité (liaisons réponses incluses)
        entity.setQuiz(quiz);                           // Rattache la question au quiz parent
        Question saved = questionRepository.save(entity);
        return questionMapper.toDTO(saved);             // Conversion Entité -> DTO
    }

    /**
     * Récupère une question par son identifiant.
     *
     * @param id identifiant unique de la question
     * @return DTO correspondant
     */
    @Transactional(readOnly = true)
    public QuestionDTO getById(Long id) {
        Question entity = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Question introuvable avec l'ID : " + id));
        return questionMapper.toDTO(entity);
    }

    /**
     * Récupère toutes les questions d'un quiz, triées selon leur ordre d'affichage.
     *
     * @param quizId identifiant du quiz
     * @return liste ordonnée des DTOs de questions
     */
    @Transactional(readOnly = true)
    public List<QuestionDTO> getByQuizId(Long quizId) {
        return questionRepository.findByQuizIdOrderByOrdreAsc(quizId).stream()
                .map(questionMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Met à jour les informations principales d'une question existante.
     *
     * @param id  identifiant de la question à modifier
     * @param dto nouvelles données
     * @return DTO mis à jour
     */
    public QuestionDTO update(Long id, QuestionDTO dto) {
        Question existing = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Question introuvable avec l'ID : " + id));

        existing.setEnonce(dto.getEnonce()); // Met à jour l'énoncé
        existing.setType(dto.getType());     // Met à jour le type (QCM, VRAI_FAUX, etc.)
        existing.setOrdre(dto.getOrdre());   // Met à jour l'ordre d'affichage
        return questionMapper.toDTO(questionRepository.save(existing));
    }

    /**
     * Supprime une question par son identifiant.
     *
     * @param id identifiant de la question à supprimer
     */
    public void delete(Long id) {
        if (!questionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Question introuvable avec l'ID : " + id);
        }
        questionRepository.deleteById(id);
    }
}