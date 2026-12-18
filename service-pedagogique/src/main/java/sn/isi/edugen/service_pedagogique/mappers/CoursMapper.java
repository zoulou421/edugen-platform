package sn.isi.edugen.service_pedagogique.mappers;

import org.springframework.stereotype.Component;
import sn.isi.edugen.service_pedagogique.dtos.CoursDTO;
import sn.isi.edugen.service_pedagogique.entities.Cours;

/**
 * Composant de conversion bidirectionnelle entre l'entité {@link Cours} et {@link CoursDTO}.
 */
@Component // Bean Spring injectable
public class CoursMapper {

    /**
     * Convertit un {@link CoursDTO} en entité JPA {@link Cours}.
     *
     * @param dto données du cours
     * @return entité JPA prête à être sauvegardée
     */
    public Cours toEntity(CoursDTO dto) {
        if (dto == null) { // Protection contre les références nulles
            return null;
        }
        Cours cours = new Cours();                          // Instancie la classe fille Cours
        cours.setMatiereId(dto.getMatiereId());             // Attribut hérité de ContenuGenere
        cours.setUtilisateurId(dto.getUtilisateurId());     // Attribut hérité de ContenuGenere
        cours.setTitre(dto.getTitre());                     // Attribut hérité de ContenuGenere
        cours.setConsigne(dto.getConsigne());               // Attribut hérité de ContenuGenere
        cours.setContenu(dto.getContenu());                 // Attribut spécifique à Cours
        cours.setNiveau(dto.getNiveau());                   // Attribut spécifique à Cours
        // Si un statut est explicitement fourni, on l'utilise ; sinon "GENERE" par défaut
        if (dto.getStatut() != null && !dto.getStatut().isBlank()) {
            cours.setStatut(dto.getStatut());
        }
        return cours;
    }

    /**
     * Convertit une entité {@link Cours} en {@link CoursDTO}.
     *
     * @param cours entité issue de la base de données
     * @return DTO destiné à la réponse JSON
     */
    public CoursDTO toDTO(Cours cours) {
        if (cours == null) { // Protection contre les références nulles
            return null;
        }
        CoursDTO dto = new CoursDTO();                      // Instancie le DTO
        dto.setId(cours.getId());                           // Copie l'ID partagé avec contenu_genere
        dto.setMatiereId(cours.getMatiereId());             // Copie l'ID de matière
        dto.setUtilisateurId(cours.getUtilisateurId());     // Copie l'ID du demandeur
        dto.setTitre(cours.getTitre());                     // Copie le titre
        dto.setConsigne(cours.getConsigne());               // Copie la consigne initiale
        dto.setContenu(cours.getContenu());                 // Copie le contenu structuré du cours
        dto.setNiveau(cours.getNiveau());                   // Copie le niveau académique
        dto.setStatut(cours.getStatut());                   // Copie le statut (GENERE, VALIDE, REJETE, PUBLIE)
        dto.setDateGeneration(cours.getDateGeneration());   // Copie la date de génération
        dto.setDatePublication(cours.getDatePublication()); // Copie la date de publication
        return dto;
    }
}