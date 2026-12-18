package sn.isi.edugen.service_pedagogique.mappers;

import org.springframework.stereotype.Component;
import sn.isi.edugen.service_pedagogique.dtos.ReponseDTO;
import sn.isi.edugen.service_pedagogique.entities.Reponse;

/**
 * Composant de conversion bidirectionnelle entre l'entité {@link Reponse} et {@link ReponseDTO}.
 */
@Component // Bean Spring injectable
public class ReponseMapper {

    /**
     * Convertit un {@link ReponseDTO} en entité JPA {@link Reponse}.
     * Note : la liaison {@code question} est attachée par {@link QuestionMapper} ou le service parent.
     *
     * @param dto données de la réponse
     * @return entité JPA prête à être persistée
     */
    public Reponse toEntity(ReponseDTO dto) {
        if (dto == null) { // Protection contre les références nulles
            return null;
        }
        Reponse entity = new Reponse();               // Instancie l'entité Reponse
        entity.setId(dto.getId());                    // Copie l'ID (null en création)
        entity.setTexte(dto.getTexte());              // Copie le libellé de la proposition
        entity.setEstCorrecte(dto.getEstCorrecte());  // Copie l'indicateur de bonne réponse
        return entity;
    }

    /**
     * Convertit une entité JPA {@link Reponse} en {@link ReponseDTO}.
     *
     * @param entity entité récupérée depuis PostgreSQL
     * @return DTO destiné à la réponse JSON
     */
    public ReponseDTO toDTO(Reponse entity) {
        if (entity == null) { // Protection contre les références nulles
            return null;
        }
        ReponseDTO dto = new ReponseDTO();            // Instancie le DTO
        dto.setId(entity.getId());                    // Copie l'identifiant unique
        if (entity.getQuestion() != null) {           // Évite un NullPointerException
            dto.setQuestionId(entity.getQuestion().getId()); // Copie l'ID de la question parente
        }
        dto.setTexte(entity.getTexte());              // Copie le texte de la proposition
        dto.setEstCorrecte(entity.getEstCorrecte());  // Copie le booléen estCorrecte
        return dto;
    }
}