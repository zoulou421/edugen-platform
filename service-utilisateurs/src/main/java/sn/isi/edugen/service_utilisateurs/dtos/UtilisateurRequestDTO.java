package sn.isi.edugen.service_utilisateurs.dtos;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;

/**
 * DTO entrant pour la création ou la mise à jour d'un profil utilisateur.
 */
public record UtilisateurRequestDTO(
        @Size(max = 100, message = "L'identifiant Keycloak ne doit pas dépasser 100 caractères")
        String keycloakId,

        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
        String nom,

        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 100, message = "Le prénom ne doit pas dépasser 100 caractères")
        String prenom,

        @NotBlank(message = "L'adresse email est obligatoire")
        @Email(message = "Le format de l'adresse email est invalide")
        @Size(max = 150, message = "L'email ne doit pas dépasser 150 caractères")
        String email,

        @Size(max = 30, message = "Le statut ne doit pas dépasser 30 caractères")
        String statut,

        Set<String> roles
) {}
