package sn.isi.edugen.service_pedagogique.mappers;

import org.springframework.stereotype.Component;
import sn.isi.edugen.service_pedagogique.dtos.ContenuGenereResponseDTO;
import sn.isi.edugen.service_pedagogique.entities.ContenuGenere;
import sn.isi.edugen.service_pedagogique.entities.Cours;
import sn.isi.edugen.service_pedagogique.entities.Quiz;

/**
 * Composant chargé de convertir une entité {@link ContenuGenere} (abstraite)
 * en {@link ContenuGenereResponseDTO} pour les listes de validation (F10),
 * de publication (F17) et de consultation (F11).
 */
@Component // Déclare cette classe comme Bean Spring injectable dans la couche service
public class ContenuGenereMapper {

    /**
     * Convertit un contenu généré ({@link Cours} ou {@link Quiz}) en DTO générique de réponse.
     *
     * @param entity instance concrète héritant de {@link ContenuGenere}
     * @return DTO formaté pour l'API REST, ou {@code null} si l'entité est nulle
     */
    public ContenuGenereResponseDTO toResponseDTO(ContenuGenere entity) {
        if (entity == null) { // Protection contre les références nulles
            return null;
        }

        ContenuGenereResponseDTO dto = new ContenuGenereResponseDTO(); // Instancie le DTO de réponse
        dto.setId(entity.getId());                                     // Copie l'identifiant unique
        dto.setMatiereId(entity.getMatiereId());                       // Copie l'ID de la matière
        dto.setUtilisateurId(entity.getUtilisateurId());               // Copie l'ID du demandeur
        dto.setTitre(entity.getTitre());                               // Copie le titre
        dto.setConsigne(entity.getConsigne());                         // Copie la consigne initiale
        dto.setDateGeneration(entity.getDateGeneration());             // Copie la date de génération
        dto.setStatut(entity.getStatut());                             // Copie le statut (GENERE, VALIDE, REJETE, PUBLIE)
        dto.setDatePublication(entity.getDatePublication());           // Copie la date de publication (nullable)

        // Détermine le type concret de l'entité pour faciliter l'affichage côté frontend Angular
        if (entity instanceof Cours) {
            dto.setTypeContenu("COURS");
        } else if (entity instanceof Quiz) {
            dto.setTypeContenu("QUIZ");
        } else {
            dto.setTypeContenu("INCONNU");
        }

        return dto;
    }
}