package sn.isi.edugen.service_utilisateurs.mappers;


import org.springframework.stereotype.Component;
import sn.isi.edugen.service_utilisateurs.dtos.UtilisateurRequestDTO;
import sn.isi.edugen.service_utilisateurs.dtos.UtilisateurResponseDTO;
import sn.isi.edugen.service_utilisateurs.entities.Role;
import sn.isi.edugen.service_utilisateurs.entities.Utilisateur;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Composant responsable de la conversion entre les entités JPA Utilisateur
 * et les objets de transfert DTO exposés par l'API REST.
 */
@Component
public class UtilisateurMapper {

    public Utilisateur toEntity(UtilisateurRequestDTO dto, Set<Role> roles) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setKeycloakId(dto.keycloakId());
        utilisateur.setNom(dto.nom());
        utilisateur.setPrenom(dto.prenom());
        utilisateur.setEmail(dto.email());
        utilisateur.setStatut(dto.statut() != null && !dto.statut().isBlank() ? dto.statut() : "ACTIF");
        utilisateur.setRoles(roles);
        return utilisateur;
    }

    public void updateEntityFromDto(UtilisateurRequestDTO dto, Utilisateur utilisateur, Set<Role> roles) {
        if (dto.keycloakId() != null) {
            utilisateur.setKeycloakId(dto.keycloakId());
        }
        utilisateur.setNom(dto.nom());
        utilisateur.setPrenom(dto.prenom());
        utilisateur.setEmail(dto.email());
        if (dto.statut() != null && !dto.statut().isBlank()) {
            utilisateur.setStatut(dto.statut());
        }
        if (roles != null && !roles.isEmpty()) {
            utilisateur.setRoles(roles);
        }
    }

    public UtilisateurResponseDTO toResponseDto(Utilisateur utilisateur) {
        Set<String> libellesRoles = utilisateur.getRoles()
                .stream()
                .map(Role::getLibelle)
                .collect(Collectors.toSet());

        return new UtilisateurResponseDTO(
                utilisateur.getId(),
                utilisateur.getKeycloakId(),
                utilisateur.getNom(),
                utilisateur.getPrenom(),
                utilisateur.getEmail(),
                utilisateur.getStatut(),
                utilisateur.getDateCreation(),
                libellesRoles
        );
    }
}