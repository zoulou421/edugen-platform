package sn.isi.edugen.service_utilisateurs.mappers;

import org.springframework.stereotype.Component;
import sn.isi.edugen.service_utilisateurs.dtos.UtilisateurRequestDTO;
import sn.isi.edugen.service_utilisateurs.dtos.UtilisateurResponseDTO;
import sn.isi.edugen.service_utilisateurs.entities.Matiere;
import sn.isi.edugen.service_utilisateurs.entities.Role;
import sn.isi.edugen.service_utilisateurs.entities.Utilisateur;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Composant Spring responsable de la conversion (mapping) bidirectionnelle
 * entre les entités JPA persistantes (Utilisateur, Role, Matiere) et les objets de
 * transfert de données immuables (UtilisateurRequestDTO, UtilisateurResponseDTO)
 * exposés par l'API REST.
 *
 * Rôle architectural :
 * 1. Alléger la couche métier (UtilisateurService) en centralisant toute la logique
 *    de transformation et de recopie d'attributs dans une classe dédiée.
 * 2. Garantir l'étanchéité entre le modèle relationnel PostgreSQL et le contrat JSON REST.
 * 3. Encapsuler les règles par défaut lors de la construction ou mise à jour d'un profil.
 */
@Component // Déclare cette classe comme un Bean Spring géré par le conteneur IoC (injectable dans UtilisateurService)
public class UtilisateurMapper {

    /**
     * Convertit un DTO entrant (UtilisateurRequestDTO) en une nouvelle entité JPA Utilisateur
     * prête à être insérée en base de données lors d'une création de compte.
     *
     * @param dto   Le record contenant les données validées reçues dans la requête HTTP POST
     * @param roles L'ensemble des entités Role préalablement résolues depuis PostgreSQL par le service
     * @return Une nouvelle instance de l'entité Utilisateur initialisée (sans ID, qui sera généré par PostgreSQL)
     */
    public Utilisateur toEntity(UtilisateurRequestDTO dto, Set<Role> roles) {
        // Instanciation d'une nouvelle entité JPA vierge
        Utilisateur utilisateur = new Utilisateur();

        // Recopie des attributs d'identité depuis les accesseurs du record UtilisateurRequestDTO
        utilisateur.setKeycloakId(dto.keycloakId());
        utilisateur.setNom(dto.nom());
        utilisateur.setPrenom(dto.prenom());
        utilisateur.setEmail(dto.email());

        // Gestion défensive du statut :
        // Si un statut non vide est fourni dans la requête, on l'applique ;
        // sinon, on force la valeur par défaut "ACTIF".
        utilisateur.setStatut(dto.statut() != null && !dto.statut().isBlank() ? dto.statut() : "ACTIF");

        // Association de l'ensemble des rôles métiers (alimentera la table de jointure utilisateur_role)
        utilisateur.setRoles(roles);

        return utilisateur;
    }

    /**
     * Met à jour les champs modifiables d'une entité Utilisateur existante à partir
     * des nouvelles données reçues dans un UtilisateurRequestDTO (requête HTTP PUT).
     *
     * Note importante :
     * Cette méthode modifie directement l'entité gérée par la session Hibernate (Dirty Checking),
     * sans toucher à sa clé primaire (id) ni à sa date de création historique (dateCreation).
     *
     * @param dto         Le record contenant les nouvelles valeurs soumises par le client
     * @param utilisateur L'entité JPA existante préalablement chargée depuis PostgreSQL
     * @param roles       Le nouvel ensemble d'entités Role (peut être null/vide si inchangé)
     */
    public void updateEntityFromDto(UtilisateurRequestDTO dto, Utilisateur utilisateur, Set<Role> roles) {
        // Ne remplace le keycloakId que s'il est explicitement fourni (évite d'écraser un lien SSO existant par null)
        if (dto.keycloakId() != null) {
            utilisateur.setKeycloakId(dto.keycloakId());
        }

        // Mise à jour systématique des informations nominatives obligatoires
        utilisateur.setNom(dto.nom());
        utilisateur.setPrenom(dto.prenom());
        utilisateur.setEmail(dto.email());

        // Mise à jour conditionnelle du statut uniquement si une nouvelle valeur non vide est transmise
        if (dto.statut() != null && !dto.statut().isBlank()) {
            utilisateur.setStatut(dto.statut());
        }

        // Mise à jour des rôles uniquement si une collection non vide a été fournie
        if (roles != null && !roles.isEmpty()) {
            utilisateur.setRoles(roles);
        }
    }

    /**
     * Convertit une entité JPA Utilisateur en un record UtilisateurResponseDTO
     * prêt à être sérialisé en JSON dans la réponse HTTP sortante.
     *
     * @param utilisateur L'entité JPA extraite de PostgreSQL
     * @return Un record UtilisateurResponseDTO immuable contenant les données publiques,
     *         les libellés de rôles et les intitulés des matières affectées
     */
    public UtilisateurResponseDTO toResponseDto(Utilisateur utilisateur) {
        // Transformation (aplatissement) de Set<Role> en Set<String> via l'API Stream Java :
        // Pour chaque objet Role associé à l'utilisateur, on extrait uniquement son libellé textuel
        // (ex: "ADMINISTRATEUR", "ENSEIGNANT") afin de produire un tableau JSON simple.
        Set<String> libellesRoles = (utilisateur.getRoles() == null)
                ? Collections.emptySet()
                : utilisateur.getRoles()
                .stream()
                .map(Role::getLibelle)
                .collect(Collectors.toSet());

        // Transformation (aplatissement) de Set<Matiere> en Set<String> via l'API Stream Java :
        // Pour chaque matière affectée à l'utilisateur (via la table utilisateur_matiere),
        // on extrait directement son intitulé complet (ex : "Architecture Microservices").
        Set<String> intitulesMatieres = (utilisateur.getMatieres() == null)
                ? Collections.emptySet()
                : utilisateur.getMatieres()
                .stream()
                .map(Matiere::getIntitule)
                .collect(Collectors.toSet());

        // Construction et retour du record immuable destiné au client REST
        return new UtilisateurResponseDTO(
                utilisateur.getId(),
                utilisateur.getKeycloakId(),
                utilisateur.getNom(),
                utilisateur.getPrenom(),
                utilisateur.getEmail(),
                utilisateur.getStatut(),
                utilisateur.getDateCreation(),
                libellesRoles,
                intitulesMatieres
        );
    }
}