package sn.isi.edugen.service_utilisateurs.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;

/**
 * DTO (Data Transfer Object) entrant utilisé pour recevoir et valider
 * les données JSON lors de la création (POST) ou de la mise à jour (PUT)
 * d'un profil utilisateur par un administrateur.
 *
 * Rôle architectural :
 * 1. Sécuriser la frontière d'entrée de l'API REST grâce à Jakarta Bean Validation :
 *    toute donnée invalide est bloquée dès le Contrôleur (via @Valid) et interceptée
 *    par le GlobalExceptionHandler pour renvoyer une erreur HTTP 400 structurée.
 * 2. Protéger les champs système (id, dateCreation) contre toute modification externe
 *    (prévention de la faille "Mass Assignment").
 * 3. Aligner les contraintes de taille applicatives sur les contraintes SQL de la table
 *    "public.utilisateur" dans PostgreSQL.
 *
 * Exemple de payload JSON attendu en entrée :
 * {
 *   "keycloakId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
 *   "nom": "Diop",
 *   "prenom": "Fatou",
 *   "email": "fatou.diop@isi.sn",
 *   "statut": "ACTIF",
 *   "roles": ["ENSEIGNANT"]
 * }
 *
 * @param keycloakId Identifiant UUID Keycloak (facultatif lors d'une pré-création manuelle)
 * @param nom        Nom de famille de l'utilisateur (obligatoire, max 100 caractères)
 * @param prenom     Prénom(s) de l'utilisateur (obligatoire, max 100 caractères)
 * @param email      Adresse email valide et unique (obligatoire, max 150 caractères)
 * @param statut     État du compte (facultatif, défaut "ACTIF", max 30 caractères)
 * @param roles      Ensemble des libellés de rôles à affecter (ex : ["ENSEIGNANT"])
 */
public record UtilisateurRequestDTO(

        // Identifiant unique provenant de Keycloak (claim "sub").
        // Facultatif ici (pas de @NotBlank) car un administrateur peut pré-enregistrer un compte
        // avant la première connexion SSO de l'utilisateur ; limité à 100 caractères comme en SQL.
        @Size(max = 100, message = "L'identifiant Keycloak ne doit pas dépasser 100 caractères")
        String keycloakId,

        // Nom de famille de l'utilisateur.
        // @NotBlank vérifie que la chaîne n'est ni null, ni vide (""), ni composée uniquement d'espaces ("   ").
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
        String nom,

        // Prénom de l'utilisateur.
        // Obligatoire et limité à 100 caractères pour correspondre à la colonne VARCHAR(100) en base.
        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 100, message = "Le prénom ne doit pas dépasser 100 caractères")
        String prenom,

        // Adresse électronique professionnelle ou académique.
        // @NotBlank interdit une valeur vide, @Email vérifie la syntaxe standard (ex: nom@domaine.sn),
        // et @Size(max = 150) correspond à la contrainte VARCHAR(150) de PostgreSQL.
        @NotBlank(message = "L'adresse email est obligatoire")
        @Email(message = "Le format de l'adresse email est invalide")
        @Size(max = 150, message = "L'email ne doit pas dépasser 150 caractères")
        String email,

        // Statut administratif du compte (ex : "ACTIF", "SUSPENDU", "INACTIF").
        // Facultatif : s'il n'est pas fourni, l'entité Utilisateur appliquera "ACTIF" par défaut.
        @Size(max = 30, message = "Le statut ne doit pas dépasser 30 caractères")
        String statut,

        // Ensemble (Set) sans doublon des libellés de rôles demandés pour cet utilisateur
        // (ex : ["APPRENANT"] ou ["ENSEIGNANT", "ADMINISTRATEUR"]).
        Set<String> roles
) {}