package sn.isi.edugen.service_pedagogique.mappers;

import org.springframework.stereotype.Component;
import sn.isi.edugen.service_pedagogique.dtos.QuestionDTO;
import sn.isi.edugen.service_pedagogique.dtos.QuizDTO;
import sn.isi.edugen.service_pedagogique.entities.Question;
import sn.isi.edugen.service_pedagogique.entities.Quiz;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Composant de conversion bidirectionnelle entre l'entité {@link Quiz} et {@link QuizDTO},
 * incluant le mapping récursif de ses {@link Question} et {@code Reponse}.
 */
@Component // Bean Spring injectable
public class QuizMapper {

    /** Mapper délégué pour convertir les questions du quiz. */
    private final QuestionMapper questionMapper;

    /**
     * Injection par constructeur du {@link QuestionMapper}.
     *
     * @param questionMapper mapper des questions
     */
    public QuizMapper(QuestionMapper questionMapper) {
        this.questionMapper = questionMapper;
    }

    /**
     * Convertit un {@link QuizDTO} en entité JPA {@link Quiz}.
     *
     * @param dto données du quiz généré (depuis service-quiz ou API REST)
     * @return entité JPA prête à être sauvegardée en cascade
     */
    public Quiz toEntity(QuizDTO dto) {
        if (dto == null) { // Protection contre les références nulles
            return null;
        }
        Quiz quiz = new Quiz();                              // Instancie l'entité fille Quiz
        quiz.setMatiereId(dto.getMatiereId());               // Attribut hérité de ContenuGenere
        quiz.setUtilisateurId(dto.getUtilisateurId());       // Attribut hérité de ContenuGenere
        quiz.setTitre(dto.getTitre());                       // Attribut hérité de ContenuGenere
        quiz.setConsigne(dto.getConsigne());                 // Attribut hérité de ContenuGenere
        quiz.setType(dto.getType());                         // QUIZ ou EVALUATION
        quiz.setDuree(dto.getDuree());                       // Durée en minutes
        quiz.setNoteMax(dto.getNoteMax());                   // Note maximale

        // Si un statut explicite est fourni, on l'applique ; sinon "GENERE" par défaut
        if (dto.getStatut() != null && !dto.getStatut().isBlank()) {
            quiz.setStatut(dto.getStatut());
        }

        // Convertit chaque QuestionDTO en entité Question et lie la relation bidirectionnelle
        if (dto.getQuestions() != null) {
            List<Question> questions = dto.getQuestions().stream()
                    .map(questionDto -> {
                        Question question = questionMapper.toEntity(questionDto);
                        question.setQuiz(quiz); // Lie la question à ce quiz (FK quiz_id)
                        return question;
                    })
                    .collect(Collectors.toList());
            quiz.setQuestions(questions);
        }

        return quiz;
    }

    /**
     * Convertit une entité JPA {@link Quiz} en {@link QuizDTO}.
     *
     * @param quiz entité issue de PostgreSQL
     * @return DTO complet prêt à être sérialisé en JSON
     */
    public QuizDTO toDTO(Quiz quiz) {
        if (quiz == null) { // Protection contre les références nulles
            return null;
        }
        QuizDTO dto = new QuizDTO();
        dto.setId(quiz.getId());
        dto.setMatiereId(quiz.getMatiereId());
        dto.setUtilisateurId(quiz.getUtilisateurId());
        dto.setTitre(quiz.getTitre());
        dto.setConsigne(quiz.getConsigne());
        dto.setType(quiz.getType());
        dto.setDuree(quiz.getDuree());
        dto.setNoteMax(quiz.getNoteMax());
        dto.setStatut(quiz.getStatut());
        dto.setDateGeneration(quiz.getDateGeneration());
        dto.setDatePublication(quiz.getDatePublication());

        // Convertit les questions associées en DTOs
        if (quiz.getQuestions() != null) {
            List<QuestionDTO> questionsDto = quiz.getQuestions().stream()
                    .map(questionMapper::toDTO)
                    .collect(Collectors.toList());
            dto.setQuestions(questionsDto);
        }

        return dto;
    }
}