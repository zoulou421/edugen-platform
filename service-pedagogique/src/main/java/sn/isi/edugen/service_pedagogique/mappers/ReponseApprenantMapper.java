package sn.isi.edugen.service_pedagogique.mappers;

import org.springframework.stereotype.Component;
import sn.isi.edugen.service_pedagogique.dtos.ReponseApprenantDTO;
import sn.isi.edugen.service_pedagogique.entities.ReponseApprenant;

/**
 * Composant de conversion entre l'entité {@link ReponseApprenant} et {@link ReponseApprenantDTO}.
 */
@Component // Bean Spring injectable
public class ReponseApprenantMapper {

    /**
     * Convertit une entité {@link ReponseApprenant} en {@link ReponseApprenantDTO}.
     * Note : la création de l'entité depuis le DTO se fait dans le service qui charge
     * les références JPA ({@code Question}, {@code Reponse}, {@code Resultat}) depuis les repositories.
     *
     * @param entity entité récupérée depuis PostgreSQL
     * @return DTO destiné à l'API REST
     */
    public ReponseApprenantDTO toDTO(ReponseApprenant entity) {
        if (entity == null) { // Protection contre les références nulles
            return null;
        }
        ReponseApprenantDTO dto = new ReponseApprenantDTO(); // Instancie le DTO
        dto.setId(entity.getId());                           // Copie l'ID unique
        if (entity.getResultat() != null) {                  // Copie l'ID du résultat parent
            dto.setResultatId(entity.getResultat().getId());
        }
        if (entity.getQuestion() != null) {                  // Copie l'ID de la question
            dto.setQuestionId(entity.getQuestion().getId());
        }
        if (entity.getReponseSelectionnee() != null) {       // Copie l'ID de la réponse choisie (nullable)
            dto.setReponseId(entity.getReponseSelectionnee().getId());
        }
        dto.setReponseLibre(entity.getReponseLibre());       // Copie la réponse libre éventuelle
        dto.setEstCorrecte(entity.getEstCorrecte());         // Copie le résultat de correction
        dto.setPointsObtenus(entity.getPointsObtenus());     // Copie les points obtenus
        return dto;
    }
}