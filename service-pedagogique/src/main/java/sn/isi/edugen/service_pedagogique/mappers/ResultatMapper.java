package sn.isi.edugen.service_pedagogique.mappers;

import org.springframework.stereotype.Component;
import sn.isi.edugen.service_pedagogique.dtos.ReponseApprenantDTO;
import sn.isi.edugen.service_pedagogique.dtos.ResultatDTO;
import sn.isi.edugen.service_pedagogique.entities.Resultat;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Composant de conversion entre l'entité {@link Resultat} et {@link ResultatDTO},
 * incluant le détail des réponses soumises par l'apprenant ({@code ReponseApprenant}).
 */
@Component // Bean Spring injectable
public class ResultatMapper {

    /** Mapper délégué pour convertir les réponses détaillées de l'apprenant. */
    private final ReponseApprenantMapper reponseApprenantMapper;

    /**
     * Injection par constructeur du {@link ReponseApprenantMapper}.
     *
     * @param reponseApprenantMapper mapper des réponses de l'apprenant
     */
    public ResultatMapper(ReponseApprenantMapper reponseApprenantMapper) {
        this.reponseApprenantMapper = reponseApprenantMapper;
    }

    /**
     * Convertit une entité {@link Resultat} en {@link ResultatDTO}.
     *
     * @param entity résultat enregistré en base PostgreSQL
     * @return DTO complet prêt à être renvoyé au frontend Angular
     */
    public ResultatDTO toDTO(Resultat entity) {
        if (entity == null) { // Protection contre les références nulles
            return null;
        }
        ResultatDTO dto = new ResultatDTO();                       // Instancie le DTO
        dto.setId(entity.getId());                                 // Copie l'ID unique
        dto.setUtilisateurId(entity.getUtilisateurId());           // Copie l'ID de l'apprenant
        if (entity.getQuiz() != null) {                            // Évite un NullPointerException
            dto.setQuizId(entity.getQuiz().getId());               // Copie l'ID du quiz
            dto.setQuizTitre(entity.getQuiz().getTitre());         // Copie le titre du quiz
        }
        dto.setScore(entity.getScore());                           // Copie le score obtenu
        dto.setDateRealisation(entity.getDateRealisation());       // Copie la date de réalisation
        dto.setTentative(entity.getTentative());                   // Copie le numéro de tentative

        // Convertit le détail des réponses de l'apprenant
        if (entity.getReponsesApprenant() != null) {
            List<ReponseApprenantDTO> reponsesDto = entity.getReponsesApprenant().stream()
                    .map(reponseApprenantMapper::toDTO)
                    .collect(Collectors.toList());
            dto.setReponsesApprenant(reponsesDto);
        }

        return dto;
    }
}