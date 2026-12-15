package sn.isi.edugen.service_utilisateurs.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import sn.isi.edugen.service_utilisateurs.dtos.UtilisateurRequestDTO;
import sn.isi.edugen.service_utilisateurs.dtos.UtilisateurResponseDTO;
import sn.isi.edugen.service_utilisateurs.services.UtilisateurService;

import java.util.List;

/**
 * Contrôleur REST (couche présentation) exposant les opérations CRUD de gestion
 * des utilisateurs, l'endpoint de synchronisation automatique du profil connecté
 * à partir du jeton JWT Keycloak, ainsi que l'affectation et le retrait des matières
 * enseignées.
 *
 * Rôle architectural et sécurité (contraintes CQ1, CQ2 et CQ8) :
 * 1. Exposer une interface HTTP/JSON standardisée sous le préfixe versionné "/api/v1/utilisateurs"[cite: 7].
 * 2. Protéger les routes d'administration via le contrôle d'accès basé sur les rôles (RBAC
 *    avec {@code @PreAuthorize("hasRole('ADMINISTRATEUR')")}), empêchant toute élévation de
 *    privilèges par un enseignant ou un apprenant (prévention Broken Access Control).
 * 3. Extraire le jeton JWT authentifié via {@code @AuthenticationPrincipal} pour permettre la
 *    synchronisation du profil courant sur la route "/me" à tout utilisateur authentifié[cite: 7].
 * 4. Valider les données JSON entrantes grâce à {@code @Valid} avant de déléguer tout traitement
 *    métier à {@link UtilisateurService}[cite: 7].
 */
@RestController // Combine @Controller et @ResponseBody : toutes les méthodes retournent directement du JSON sérialisé par Jackson[cite: 7]
@RequestMapping("/api/v1/utilisateurs") // Préfixe d'URL commun à tous les endpoints de ce contrôleur (routé par passerelle-api)[cite: 7]
@Tag(name = "Utilisateurs", description = "Gestion des comptes utilisateurs, rôles et affectations de matières (F1, F2, F15)")
@SecurityRequirement(name = "bearerAuth")
public class UtilisateurController {

    // Référence immuable vers la couche service contenant la logique métier[cite: 7]
    private final UtilisateurService utilisateurService;

    /**
     * Injection de dépendance par constructeur (bonne pratique Spring recommandée)[cite: 7].
     *
     * @param utilisateurService Service métier gérant les utilisateurs, leurs matières et la synchro Keycloak[cite: 7]
     */
    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    /**
     * Endpoint GET /api/v1/utilisateurs/me[cite: 7]
     * Récupère ou crée automatiquement (Just-In-Time Provisioning) le profil PostgreSQL
     * de l'utilisateur actuellement authentifié via son jeton JWT Keycloak[cite: 7].
     *
     * Sécurité :
     * Accessible à tout utilisateur authentifié ({@code isAuthenticated()}), quel que soit son rôle
     * (ADMINISTRATEUR, ENSEIGNANT ou APPRENANT).
     *
     * @param jwt Le jeton JWT Keycloak de l'utilisateur appelant[cite: 7]
     * @return HTTP 200 (OK) avec le profil complet UtilisateurResponseDTO en JSON[cite: 7]
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Synchroniser et consulter son propre profil", description = "Just-In-Time Provisioning à partir du jeton JWT Keycloak")
    public ResponseEntity<UtilisateurResponseDTO> profilCourant(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(utilisateurService.synchroniserDepuisJwt(jwt));
    }

    /**
     * Endpoint GET /api/v1/utilisateurs[cite: 7]
     * Retourne la liste complète de tous les utilisateurs enregistrés dans EduGen[cite: 7].
     *
     * Sécurité :
     * Strictement réservé aux utilisateurs disposant du rôle {@code ADMINISTRATEUR}.
     *
     * @return HTTP 200 (OK) contenant le tableau JSON des UtilisateurResponseDTO[cite: 7]
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Lister tous les utilisateurs", description = "Réservé aux administrateurs")
    public ResponseEntity<List<UtilisateurResponseDTO>> listerTous() {
        return ResponseEntity.ok(utilisateurService.listerTous());
    }

    /**
     * Endpoint GET /api/v1/utilisateurs/{id}[cite: 7]
     * Recherche et retourne le profil détaillé d'un utilisateur à partir de son ID interne[cite: 7].
     *
     * Sécurité :
     * Strictement réservé aux utilisateurs disposant du rôle {@code ADMINISTRATEUR}.
     *
     * @param id Identifiant primaire extrait dynamiquement de l'URL (ex: /api/v1/utilisateurs/1)[cite: 7]
     * @return HTTP 200 (OK) avec le DTO utilisateur, ou HTTP 404 (Not Found) via GlobalExceptionHandler si inexistant[cite: 7]
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Consulter un utilisateur par son identifiant", description = "Réservé aux administrateurs")
    public ResponseEntity<UtilisateurResponseDTO> trouverParId(@PathVariable Integer id) {
        return ResponseEntity.ok(utilisateurService.trouverParId(id));
    }

    /**
     * Endpoint POST /api/v1/utilisateurs[cite: 7]
     * Crée manuellement un nouveau compte utilisateur en base de données[cite: 7].
     *
     * Sécurité :
     * Strictement réservé aux utilisateurs disposant du rôle {@code ADMINISTRATEUR}.
     *
     * @param dto Données du nouvel utilisateur soumises dans le corps JSON[cite: 7]
     * @return HTTP 201 (Created) accompagné du profil créé avec son nouvel ID généré[cite: 7]
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Créer un nouveau compte utilisateur", description = "Réservé aux administrateurs")
    public ResponseEntity<UtilisateurResponseDTO> creer(@Valid @RequestBody UtilisateurRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(utilisateurService.creer(dto));
    }

    /**
     * Endpoint PUT /api/v1/utilisateurs/{id}[cite: 7]
     * Met à jour intégralement les informations et rôles d'un utilisateur existant[cite: 7].
     *
     * Sécurité :
     * Strictement réservé aux utilisateurs disposant du rôle {@code ADMINISTRATEUR}.
     *
     * @param id  Identifiant primaire de l'utilisateur à modifier (extrait de l'URL)[cite: 7]
     * @param dto Nouvelles données validées (@Valid) issues du corps JSON de la requête[cite: 7]
     * @return HTTP 200 (OK) avec le profil mis à jour, ou HTTP 404/409 en cas d'erreur métier[cite: 7]
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Modifier un utilisateur existant", description = "Réservé aux administrateurs")
    public ResponseEntity<UtilisateurResponseDTO> mettreAJour(@PathVariable Integer id,
                                                              @Valid @RequestBody UtilisateurRequestDTO dto) {
        return ResponseEntity.ok(utilisateurService.mettreAJour(id, dto));
    }

    /**
     * Endpoint DELETE /api/v1/utilisateurs/{id}[cite: 7]
     * Supprime définitivement un compte utilisateur de la base de données PostgreSQL[cite: 7].
     *
     * Sécurité :
     * Strictement réservé aux utilisateurs disposant du rôle {@code ADMINISTRATEUR}.
     *
     * @param id Identifiant primaire de l'utilisateur à supprimer[cite: 7]
     * @return HTTP 204 (No Content) si la suppression a réussi, ou HTTP 404 (Not Found) si l'ID n'existe pas[cite: 7]
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Supprimer un utilisateur", description = "Réservé aux administrateurs")
    public ResponseEntity<Void> supprimer(@PathVariable Integer id) {
        utilisateurService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Endpoint POST /api/v1/utilisateurs/{id}/matieres/{matiereId}[cite: 7]
     * Affecte une matière existante à un utilisateur (enseignant) dans la table de jointure
     * PostgreSQL "utilisateur_matiere" et déclenche une trace d'audit asynchrone dans Kafka[cite: 7].
     *
     * Sécurité :
     * Strictement réservé aux utilisateurs disposant du rôle {@code ADMINISTRATEUR}.
     *
     * @param id        Identifiant primaire de l'utilisateur cible (extrait de l'URL)[cite: 7]
     * @param matiereId Identifiant primaire de la matière à affecter (extrait de l'URL)[cite: 7]
     * @return HTTP 200 (OK) avec le profil utilisateur mis à jour contenant ses matières,
     *         ou HTTP 404 (Not Found) si l'utilisateur ou la matière n'existe pas[cite: 7]
     */
    @PostMapping("/{id}/matieres/{matiereId}")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Affecter une matière à un utilisateur", description = "Réservé aux administrateurs")
    public ResponseEntity<UtilisateurResponseDTO> affecterMatiere(@PathVariable Integer id,
                                                                  @PathVariable Integer matiereId) {
        return ResponseEntity.ok(utilisateurService.affecterMatiere(id, matiereId));
    }

    /**
     * Endpoint DELETE /api/v1/utilisateurs/{id}/matieres/{matiereId}[cite: 7]
     * Retire l'affectation d'une matière à un utilisateur (enseignant) dans la table de jointure
     * PostgreSQL "utilisateur_matiere" et déclenche une trace d'audit asynchrone dans Kafka[cite: 7].
     *
     * Sécurité :
     * Strictement réservé aux utilisateurs disposant du rôle {@code ADMINISTRATEUR}.
     *
     * @param id        Identifiant primaire de l'utilisateur cible (extrait de l'URL)[cite: 7]
     * @param matiereId Identifiant primaire de la matière à retirer (extrait de l'URL)[cite: 7]
     * @return HTTP 200 (OK) avec le profil utilisateur mis à jour après retrait de la matière,
     *         ou HTTP 404 (Not Found) si l'utilisateur ou la matière n'existe pas[cite: 7]
     */
    @DeleteMapping("/{id}/matieres/{matiereId}")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Retirer une matière à un utilisateur", description = "Réservé aux administrateurs")
    public ResponseEntity<Void> retirerMatiere(@PathVariable Integer id,
                                               @PathVariable Integer matiereId) {
        utilisateurService.retirerMatiere(id, matiereId);
        return ResponseEntity.noContent().build();
    }
}