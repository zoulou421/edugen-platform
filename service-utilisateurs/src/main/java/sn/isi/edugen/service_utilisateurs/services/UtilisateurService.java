package sn.isi.edugen.service_utilisateurs.services;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.isi.edugen.service_utilisateurs.dtos.UtilisateurRequestDTO;
import sn.isi.edugen.service_utilisateurs.dtos.UtilisateurResponseDTO;
import sn.isi.edugen.service_utilisateurs.entities.Matiere;
import sn.isi.edugen.service_utilisateurs.entities.Role;
import sn.isi.edugen.service_utilisateurs.entities.Utilisateur;
import sn.isi.edugen.service_utilisateurs.exceptions.DuplicateResourceException;
import sn.isi.edugen.service_utilisateurs.exceptions.ResourceNotFoundException;
import sn.isi.edugen.service_utilisateurs.mappers.UtilisateurMapper;
import sn.isi.edugen.service_utilisateurs.repositories.MatiereRepository;
import sn.isi.edugen.service_utilisateurs.repositories.RoleRepository;
import sn.isi.edugen.service_utilisateurs.repositories.UtilisateurRepository;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Couche Service (logique métier) responsable de la gestion des comptes utilisateurs,
 * de l'attribution des rôles, de l'affectation des matières aux enseignants, de la
 * synchronisation automatique des profils à partir des jetons JWT émis par Keycloak,
 * ainsi que de l'émission des événements d'audit vers Apache Kafka.
 *
 * Rôle architectural :
 * 1. Centraliser les règles métier (unicité des emails, résolution des rôles par défaut,
 *    vérification d'existence avant modification, suppression ou affectation de matière).
 * 2. Assurer le "Just-In-Time (JIT) Provisioning" : créer ou mettre à jour automatiquement
 *    un utilisateur dans PostgreSQL dès qu'il se connecte avec un jeton JWT Keycloak valide.
 * 3. Garantir l'atomicité des opérations en base de données grâce à @Transactional.
 * 4. Publier de manière asynchrone chaque action sensible dans Kafka via AuditEventProducer
 *    pour alimenter le microservice "service-tracabilite" (table "historique").
 */
@Service // Déclare cette classe comme un Bean métier géré par le conteneur Spring
@Transactional // Toutes les méthodes publiques s'exécutent dans une transaction SQL (commit si succès, rollback si RuntimeException)
public class UtilisateurService {

    // Dépendances injectées par constructeur (immuables grâce à "final")
    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final MatiereRepository matiereRepository;
    private final UtilisateurMapper utilisateurMapper;
    private final AuditEventProducer auditEventProducer;

    /**
     * Injection de dépendances par constructeur (recommandée par Spring).
     *
     * @param utilisateurRepository Accès aux données de la table "utilisateur"
     * @param roleRepository        Accès aux données de la table "role"
     * @param matiereRepository     Accès aux données de la table "matiere"
     * @param utilisateurMapper     Convertisseur Entité <-> DTO
     * @param auditEventProducer    Producteur Kafka chargé d'émettre les traces d'audit
     */
    public UtilisateurService(UtilisateurRepository utilisateurRepository,
                              RoleRepository roleRepository,
                              MatiereRepository matiereRepository,
                              UtilisateurMapper utilisateurMapper,
                              AuditEventProducer auditEventProducer) {
        this.utilisateurRepository = utilisateurRepository;
        this.roleRepository = roleRepository;
        this.matiereRepository = matiereRepository;
        this.utilisateurMapper = utilisateurMapper;
        this.auditEventProducer = auditEventProducer;
    }

    /**
     * Récupère l'ensemble des utilisateurs enregistrés dans la plateforme EduGen.
     *
     * @Transactional(readOnly = true) : Indique à Hibernate qu'aucune modification ne sera faite,
     * ce qui désactive le Dirty Checking et améliore les performances de lecture.
     *
     * @return La liste complète des utilisateurs convertis en UtilisateurResponseDTO
     */
    @Transactional(readOnly = true)
    public List<UtilisateurResponseDTO> listerTous() {
        return utilisateurRepository.findAll()
                .stream()
                .map(utilisateurMapper::toResponseDto) // Convertit chaque entité JPA en DTO sortant
                .toList();
    }

    /**
     * Recherche un utilisateur spécifique par son identifiant primaire PostgreSQL.
     *
     * @param id Identifiant numérique de l'utilisateur
     * @return Le profil de l'utilisateur sous forme de UtilisateurResponseDTO
     * @throws ResourceNotFoundException Si aucun utilisateur ne correspond à cet ID (HTTP 404)
     */
    @Transactional(readOnly = true)
    public UtilisateurResponseDTO trouverParId(Integer id) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec l'ID : " + id));
        return utilisateurMapper.toResponseDto(utilisateur);
    }

    /**
     * Crée manuellement un nouveau profil utilisateur (opération réservée à l'administrateur)
     * et publie un événement d'audit asynchrone dans Kafka.
     *
     * @param dto Données d'entrée validées de l'utilisateur à créer
     * @return Le profil nouvellement créé avec son ID généré par PostgreSQL
     * @throws DuplicateResourceException Si l'adresse email est déjà utilisée (HTTP 409)
     */
    public UtilisateurResponseDTO creer(UtilisateurRequestDTO dto) {
        // Règle métier : empêche la création de deux comptes avec la même adresse email
        if (utilisateurRepository.existsByEmail(dto.email())) {
            throw new DuplicateResourceException("Un utilisateur existe déjà avec l'email : " + dto.email());
        }

        // Résout les entités Role correspondantes (ou applique ROLE_APPRENANT par défaut)
        Set<Role> roles = resoudreRoles(dto.roles());

        // Transforme le DTO en entité JPA puis sauvegarde en base de données
        Utilisateur utilisateur = utilisateurMapper.toEntity(dto, roles);
        Utilisateur sauvegarde = utilisateurRepository.save(utilisateur);

        // Publication asynchrone de la trace d'audit vers Apache Kafka (utilisateurId, action, details)
        auditEventProducer.publierEvenement(
                sauvegarde.getId(),
                "CREATION_UTILISATEUR",
                "Création manuelle du profil utilisateur : " + sauvegarde.getEmail() + " (ID=" + sauvegarde.getId() + ")"
        );

        return utilisateurMapper.toResponseDto(sauvegarde);
    }

    /**
     * Met à jour les informations et les rôles d'un utilisateur existant
     * et publie un événement d'audit asynchrone dans Kafka.
     *
     * @param id  Identifiant primaire de l'utilisateur à modifier
     * @param dto Nouvelles données validées
     * @return Le profil mis à jour
     * @throws ResourceNotFoundException  Si l'ID n'existe pas (HTTP 404)
     * @throws DuplicateResourceException Si le nouvel email appartient déjà à un autre compte (HTTP 409)
     */
    public UtilisateurResponseDTO mettreAJour(Integer id, UtilisateurRequestDTO dto) {
        // 1. Vérifie que l'utilisateur cible existe bien en base
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec l'ID : " + id));

        // 2. Vérifie que le nouvel email n'est pas déjà pris par un AUTRE utilisateur (!existant.getId().equals(id))
        utilisateurRepository.findByEmail(dto.email())
                .filter(existant -> !existant.getId().equals(id))
                .ifPresent(existant -> {
                    throw new DuplicateResourceException("L'adresse email est déjà utilisée : " + dto.email());
                });

        // 3. Résout les rôles, met à jour l'entité via le mapper et persiste les changements
        Set<Role> roles = resoudreRoles(dto.roles());
        utilisateurMapper.updateEntityFromDto(dto, utilisateur, roles);
        Utilisateur sauvegarde = utilisateurRepository.save(utilisateur);

        // 4. Publication asynchrone de la trace d'audit vers Apache Kafka (utilisateurId, action, details)
        auditEventProducer.publierEvenement(
                sauvegarde.getId(),
                "MODIFICATION_UTILISATEUR",
                "Mise à jour du profil utilisateur : " + sauvegarde.getEmail() + " (ID=" + sauvegarde.getId() + ")"
        );

        return utilisateurMapper.toResponseDto(sauvegarde);
    }

    /**
     * Supprime définitivement un utilisateur de la base de données PostgreSQL
     * et publie un événement d'audit asynchrone dans Kafka.
     *
     * @param id Identifiant de l'utilisateur à supprimer
     * @throws ResourceNotFoundException Si l'utilisateur n'existe pas (HTTP 404)
     */
    public void supprimer(Integer id) {
        // Récupération de l'entité pour vérifier son existence (HTTP 404) et conserver son email pour l'audit
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec l'ID : " + id));

        String emailSupprime = utilisateur.getEmail();

        utilisateurRepository.delete(utilisateur);

        // Publication asynchrone de la trace d'audit vers Apache Kafka (utilisateurId, action, details)
        auditEventProducer.publierEvenement(
                id,
                "SUPPRESSION_UTILISATEUR",
                "Suppression définitive du profil utilisateur : " + emailSupprime + " (ID=" + id + ")"
        );
    }

    /**
     * Affecte une matière existante à un utilisateur (enseignant) dans la table de jointure
     * PostgreSQL "utilisateur_matiere" et publie un événement d'audit dans Kafka.
     *
     * @param utilisateurId Identifiant primaire de l'utilisateur cible
     * @param matiereId     Identifiant primaire de la matière à affecter
     * @return Le profil utilisateur mis à jour incluant la nouvelle matière affectée
     * @throws ResourceNotFoundException Si l'utilisateur ou la matière n'existe pas (HTTP 404)
     */
    public UtilisateurResponseDTO affecterMatiere(Integer utilisateurId, Integer matiereId) {
        // 1. Vérifie l'existence de l'utilisateur cible
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec l'ID : " + utilisateurId));

        // 2. Vérifie l'existence de la matière dans le référentiel pédagogique
        Matiere matiere = matiereRepository.findById(matiereId)
                .orElseThrow(() -> new ResourceNotFoundException("Matière introuvable avec l'ID : " + matiereId));

        // 3. Ajoute la matière à la collection Set (Hibernate insère la ligne dans "utilisateur_matiere")
        utilisateur.getMatieres().add(matiere);
        Utilisateur sauvegarde = utilisateurRepository.save(utilisateur);

        // 4. Publication asynchrone de la trace d'audit vers Apache Kafka (utilisateurId, action, details)
        auditEventProducer.publierEvenement(
                utilisateur.getId(),
                "AFFECTATION_MATIERE",
                "Affectation de la matière [" + matiere.getIntitule() + "] à l'utilisateur " + utilisateur.getEmail()
        );

        return utilisateurMapper.toResponseDto(sauvegarde);
    }

    /**
     * Retire l'affectation d'une matière à un utilisateur dans la table de jointure
     * PostgreSQL "utilisateur_matiere" et publie un événement d'audit dans Kafka.
     *
     * @param utilisateurId Identifiant primaire de l'utilisateur cible
     * @param matiereId     Identifiant primaire de la matière à retirer
     * @return Le profil utilisateur mis à jour après retrait de la matière
     * @throws ResourceNotFoundException Si l'utilisateur ou la matière n'existe pas (HTTP 404)
     */
    public UtilisateurResponseDTO retirerMatiere(Integer utilisateurId, Integer matiereId) {
        // 1. Vérifie l'existence de l'utilisateur cible
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec l'ID : " + utilisateurId));

        // 2. Vérifie l'existence de la matière cible
        Matiere matiere = matiereRepository.findById(matiereId)
                .orElseThrow(() -> new ResourceNotFoundException("Matière introuvable avec l'ID : " + matiereId));

        // 3. Retire la matière de la collection Set (Hibernate supprime la ligne dans "utilisateur_matiere")
        utilisateur.getMatieres().remove(matiere);
        Utilisateur sauvegarde = utilisateurRepository.save(utilisateur);

        // 4. Publication asynchrone de la trace d'audit vers Apache Kafka (utilisateurId, action, details)
        auditEventProducer.publierEvenement(
                utilisateur.getId(),
                "RETRAIT_MATIERE",
                "Retrait de la matière [" + matiere.getIntitule() + "] pour l'utilisateur " + utilisateur.getEmail()
        );

        return utilisateurMapper.toResponseDto(sauvegarde);
    }

    /**
     * Synchronise automatiquement l'utilisateur connecté dans PostgreSQL à partir des claims
     * de son jeton JWT Keycloak (appelé par l'endpoint GET /api/v1/utilisateurs/me).
     *
     * Logique "Upsert" (Update or Insert) :
     * - Recherche d'abord par keycloakId (claim "sub"), puis par email en secours.
     * - Si l'utilisateur n'existe pas encore dans PostgreSQL, il est créé automatiquement.
     * - Ses informations nominatives (nom, prénom, email) et ses rôles sont alignés sur Keycloak.
     *
     * @param jwt Objet Jwt décodé et validé par Spring Security OAuth2 Resource Server
     * @return Le profil synchronisé de l'utilisateur courant
     */
    public UtilisateurResponseDTO synchroniserDepuisJwt(Jwt jwt) {
        // Extraction des claims standards OpenID Connect depuis le jeton JWT Keycloak
        String keycloakId = jwt.getSubject(); // Identifiant UUID unique ("sub") dans Keycloak
        String email = jwt.getClaimAsString("email");
        String nom = jwt.getClaimAsString("family_name") != null ? jwt.getClaimAsString("family_name") : "Utilisateur";
        String prenom = jwt.getClaimAsString("given_name") != null ? jwt.getClaimAsString("given_name") : "EduGen";

        // Recherche l'utilisateur existant par keycloakId, sinon par email, sinon instancie un nouveau profil
        Utilisateur utilisateur = utilisateurRepository.findByKeycloakId(keycloakId)
                .or(() -> email != null ? utilisateurRepository.findByEmail(email) : Optional.empty())
                .orElseGet(() -> {
                    Utilisateur nouveau = new Utilisateur();
                    nouveau.setKeycloakId(keycloakId);
                    nouveau.setEmail(email != null ? email : keycloakId + "@edugen.local");
                    nouveau.setNom(nom);
                    nouveau.setPrenom(prenom);
                    nouveau.setStatut("ACTIF");
                    return nouveau;
                });

        // Mise à jour systématique du lien SSO et des informations d'identité si présentes dans le JWT
        utilisateur.setKeycloakId(keycloakId);
        if (email != null) utilisateur.setEmail(email);
        if (jwt.getClaimAsString("family_name") != null) utilisateur.setNom(nom);
        if (jwt.getClaimAsString("given_name") != null) utilisateur.setPrenom(prenom);

        // Synchronisation des rôles métier entre le jeton JWT Keycloak et PostgreSQL :
        // - Si le JWT porte des rôles métier valides, on met à jour les rôles en base.
        // - Sinon, si c'est un tout nouvel utilisateur sans rôle, on lui attribue ROLE_APPRENANT par défaut.
        Set<Role> rolesJwt = extraireRolesDepuisJwt(jwt);
        if (!rolesJwt.isEmpty()) {
            utilisateur.setRoles(rolesJwt);
        } else if (utilisateur.getRoles().isEmpty()) {
            utilisateur.setRoles(resoudreRoles(Set.of("ROLE_APPRENANT")));
        }

        // Sauvegarde en base et conversion vers le DTO sortant
        return utilisateurMapper.toResponseDto(utilisateurRepository.save(utilisateur));
    }

    /**
     * Méthode utilitaire privée convertissant un ensemble de libellés de rôles (String)
     * en entités persistantes Role issues de PostgreSQL.
     *
     * Si la liste demandée est vide ou nulle, attribue automatiquement "ROLE_APPRENANT".
     * Si un rôle n'existe pas encore dans la table "role", il est créé automatiquement.
     *
     * @param libelles Ensemble des noms de rôles demandés
     * @return Ensemble des entités JPA Role correspondantes
     */
    private Set<Role> resoudreRoles(Set<String> libelles) {
        if (libelles == null || libelles.isEmpty()) {
            return resoudreRoles(Set.of("ROLE_APPRENANT"));
        }
        return libelles.stream()
                .map(libelle -> roleRepository.findByLibelle(libelle)
                        .orElseGet(() -> roleRepository.save(new Role(libelle))))
                .collect(Collectors.toSet());
    }

    /**
     * Extrait et filtre les rôles métier EduGen depuis le claim JSON "realm_access.roles"
     * du jeton JWT Keycloak, en ignorant les rôles techniques internes de Keycloak
     * (comme "offline_access", "uma_authorization", "default-roles-edugen").
     *
     * @param jwt Le jeton JWT décodé
     * @return L'ensemble des entités Role résolues en base de données
     */
    @SuppressWarnings("unchecked")
    private Set<Role> extraireRolesDepuisJwt(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess == null || !(realmAccess.get("roles") instanceof Collection<?> rawRoles)) {
            return Collections.emptySet();
        }

        // Filtre uniquement les rôles métier reconnus par EduGen et normalise leur préfixe "ROLE_"
        Set<String> libelles = rawRoles.stream()
                .map(Object::toString)
                .filter(r -> r.startsWith("ROLE_")
                        || r.equals("ADMIN")
                        || r.equals("ADMINISTRATEUR")
                        || r.equals("ENSEIGNANT")
                        || r.equals("APPRENANT"))
                .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
                .collect(Collectors.toSet());

        return libelles.isEmpty() ? Collections.emptySet() : resoudreRoles(libelles);
    }
}