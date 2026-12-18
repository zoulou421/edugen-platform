package sn.isi.edugen.service_pedagogique.mappers;

import org.springframework.stereotype.Component;
import sn.isi.edugen.service_pedagogique.dtos.ValidationResponseDTO;
import sn.isi.edugen.service_pedagogique.entities.Validation;

/**
 * Composant de conversion entre l'entité {@link Validation} et {@link ValidationResponseDTO}.
 */
@Component // Bean Spring injectable
public class ValidationMapper {

    /**
     * Convertit une entité {@link Validation} en {@link ValidationResponseDTO}.
     *
     * @param entity validation enregistrée en base
     * @return DTO prêt à être renvoyé par l'API
     */
    public ValidationResponseDTO toResponseDTO(Validation entity) {
        if (entity == null) { // Protection contre les références nulles
            return null;
        }
        ValidationResponseDTO dto = new ValidationResponseDTO();     // Instancie le DTO
        dto.setId(entity.getId());                                   // Copie l'ID de validation
        if (entity.getContenuGenere() != null) {                     // Évite un NullPointerException
            dto.setContenuId(entity.getContenuGenere().getId());     // ID du contenu validé/rejeté
            dto.setContenuTitre(entity.getContenuGenere().getTitre()); // Titre pour l'affichage IHM
        }
        dto.setUtilisateurId(entity.getUtilisateurId());             // ID de l'enseignant validateur
        dto.setDecision(entity.getDecision());                       // VALIDE ou REJETE
        dto.setCommentaire(entity.getCommentaire());                 // Commentaire ou motif de rejet
        dto.setDateValidation(entity.getDateValidation());           // Date et heure de la validation
        return dto;
    }
}