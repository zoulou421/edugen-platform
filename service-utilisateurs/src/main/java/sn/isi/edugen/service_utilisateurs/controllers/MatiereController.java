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
import sn.isi.edugen.service_utilisateurs.dtos.MatiereRequest;
import sn.isi.edugen.service_utilisateurs.dtos.MatiereResponse;
import sn.isi.edugen.service_utilisateurs.services.MatiereService;

import java.util.List;

/**
 * Contrôleur REST exposant les opérations CRUD de gestion des matières pédagogiques
 * de la plateforme EduGen ({@code /api/v1/matieres}).
 *
 * Rôle architectural et sécurité (contraintes CQ1, CQ2 et CQ8) :
 * 1. Point d'entrée HTTP sécurisé par OAuth 2.0 / OpenID Connect (validation des jetons JWT
 *    émis par Keycloak) et contrôle d'accès basé sur les rôles (RBAC via {@code @PreAuthorize}).
 * 2. Réserve les opérations d'écriture (création, modification, suppression) au rôle
 *    {@code ADMINISTRATEUR} conformément au diagramme de cas d'utilisation (Figure 6, F16),
 *    tout en autorisant la consultation aux utilisateurs authentifiés.
 * 3. Documenté via OpenAPI / Swagger UI pour faciliter les tests d'intégration et la maintenance.
 */
@RestController
@RequestMapping("/api/v1/matieres")
@Tag(name = "Matières", description = "Gestion du référentiel des matières pédagogiques (F16)")
@SecurityRequirement(name = "bearerAuth")
public class MatiereController {

    private final MatiereService matiereService;

    /**
     * Injection du service métier des matières par constructeur explicite.
     *
     * @param matiereService Service orchestrant la logique métier et la persistance des matières
     */
    public MatiereController(MatiereService matiereService) {
        this.matiereService = matiereService;
    }

    /**
     * Crée une nouvelle matière pédagogique dans le catalogue de l'établissement.
     *
     * @param request Corps JSON validé contenant l'intitulé et la description de la matière
     * @param jwt     Jeton JWT de l'administrateur authentifié, injecté par Spring Security
     * @return Réponse HTTP 201 (Created) contenant la matière créée
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Créer une nouvelle matière", description = "Réservé aux administrateurs (F16)")
    public ResponseEntity<MatiereResponse> creerMatiere(
            @Valid @RequestBody MatiereRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        MatiereResponse created = matiereService.creerMatiere(request, jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Retourne la liste complète des matières pédagogiques disponibles.
     *
     * @return Réponse HTTP 200 (OK) avec la liste des matières
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lister toutes les matières", description = "Accessible à tout utilisateur authentifié")
    public ResponseEntity<List<MatiereResponse>> listerMatieres() {
        return ResponseEntity.ok(matiereService.listerToutesLesMatieres());
    }

    /**
     * Consulte le détail d'une matière à partir de son identifiant unique.
     *
     * @param id Identifiant numérique de la matière passé dans l'URL
     * @return Réponse HTTP 200 (OK) avec le détail de la matière
     */
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Consulter une matière par son identifiant")
    public ResponseEntity<MatiereResponse> obtenirMatiere(@PathVariable Integer id) {
        return ResponseEntity.ok(matiereService.obtenirMatiereParId(id));
    }

    /**
     * Met à jour les informations d'une matière existante.
     *
     * @param id      Identifiant de la matière à modifier
     * @param request Corps JSON validé contenant les nouvelles valeurs
     * @param jwt     Jeton JWT de l'administrateur authentifié
     * @return Réponse HTTP 200 (OK) avec la matière mise à jour
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Modifier une matière existante", description = "Réservé aux administrateurs")
    public ResponseEntity<MatiereResponse> modifierMatiere(
            @PathVariable Integer id,
            @Valid @RequestBody MatiereRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(matiereService.modifierMatiere(id, request, jwt.getSubject()));
    }

    /**
     * Supprime une matière du référentiel pédagogique.
     *
     * @param id  Identifiant de la matière à supprimer
     * @param jwt Jeton JWT de l'administrateur authentifié
     * @return Réponse HTTP 204 (No Content) confirmant la suppression
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Supprimer une matière", description = "Réservé aux administrateurs")
    public ResponseEntity<Void> supprimerMatiere(
            @PathVariable Integer id,
            @AuthenticationPrincipal Jwt jwt) {
        matiereService.supprimerMatiere(id, jwt.getSubject());
        return ResponseEntity.noContent().build();
    }
}