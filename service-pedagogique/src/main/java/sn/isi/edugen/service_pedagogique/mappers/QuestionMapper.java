package sn.isi.edugen.service_pedagogique.mappers;

import org.springframework.stereotype.Component;
import sn.isi.edugen.service_pedagogique.dtos.QuestionDTO;
import sn.isi.edugen.service_pedagogique.dtos.ReponseDTO;
import sn.isi.edugen.service_pedagogique.entities.Question;
import sn.isi.edugen.service_pedagogique.entities.Reponse;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Composant de conversion bidirectionnelle entre l'entité {@link Question} et {@link QuestionDTO},
 * incluant le mapping récursif de ses propositions de réponses ({@link Reponse}).
 */
@Component // Bean Spring injectable
public class QuestionMapper {

    /** Mapper délégué pour convertir les options de réponse associées. */
    private final ReponseMapper reponseMapper;

    /**
     * Injection par constructeur du {@link ReponseMapper}.
     *
     * @param reponseMapper mapper des propositions de réponse
     */
    public QuestionMapper(ReponseMapper reponseMapper) {
        this.reponseMapper = reponseMapper;
    }

    /**
     * Convertit un {@link QuestionDTO} en entité JPA {@link Question} avec ses réponses liées.
     *
     * @param dto données de la question
     * @return entité JPA prête à être persistée en cascade
     */
    public Question toEntity(QuestionDTO dto) {
        if (dto == null) { // Protection contre les références nulles
            return null;
        }
        Question entity = new Question();        // Instancie l'entité Question
        entity.setId(dto.getId());               // Copie l'ID (null en création)
        entity.setEnonce(dto.getEnonce());       // Copie l'énoncé
        entity.setType(dto.getType());           // Copie le type (QCM, VRAI_FAUX, etc.)
        entity.setOrdre(dto.getOrdre());         // Copie l'ordre d'affichage

        // Convertit chaque ReponseDTO en entité Reponse et maintient la relation bidirectionnelle
        if (dto.getReponses() != null) {
            List<Reponse> reponses = dto.getReponses().stream()
                    .map(reponseDto -> {
                        Reponse reponse = reponseMapper.toEntity(reponseDto);
                        reponse.setQuestion(entity); // Lie la réponse à cette question (FK question_id)
                        return reponse;
                    })
                    .collect(Collectors.toList());
            entity.setReponses(reponses);
        }

        return entity;
    }

    /**
     * Convertit une entité JPA {@link Question} en {@link QuestionDTO}.
     *
     * @param entity entité récupérée depuis PostgreSQL
     * @return DTO complet avec la liste de ses réponses
     */
    public QuestionDTO toDTO(Question entity) {
        if (entity == null) { // Protection contre les références nulles
            return null;
        }
        QuestionDTO dto = new QuestionDTO();     // Instancie le DTO
        dto.setId(entity.getId());               // Copie l'identifiant
        if (entity.getQuiz() != null) {          // Évite un NullPointerException
            dto.setQuizId(entity.getQuiz().getId()); // Copie l'ID du quiz parent
        }
        dto.setEnonce(entity.getEnonce());       // Copie l'énoncé
        dto.setType(entity.getType());           // Copie le type
        dto.setOrdre(entity.getOrdre());         // Copie l'ordre

        // Convertit la liste des entités Reponse en liste de ReponseDTO
        if (entity.getReponses() != null) {
            List<ReponseDTO> reponsesDto = entity.getReponses().stream()
                    .map(reponseMapper::toDTO)
                    .collect(Collectors.toList());
            dto.setReponses(reponsesDto);
        }

        return dto;
    }
}