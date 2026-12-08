package sn.isi.edugen.service_utilisateurs.dtos;

import java.time.LocalDate;
import java.util.Set;

/**
 * DTO sortant exposant les informations publiques d'un utilisateur et ses rôles.
 */
public record UtilisateurResponseDTO(
        Integer id,
        String keycloakId,
        String nom,
        String prenom,
        String email,
        String statut,
        LocalDate dateCreation,
        Set<String> roles
) {}