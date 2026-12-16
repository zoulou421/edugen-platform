package sn.isi.edugen.service_tracabilite.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import sn.isi.edugen.service_tracabilite.dtos.HistoriqueResponseDTO;
import sn.isi.edugen.service_tracabilite.services.HistoriqueService;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Contrôleur REST exposant les API de consultation du journal d'audit et de traçabilité
 * (fonctionnalités F13 et F14 du mémoire).
 *
 * Rôle architectural :
 * 1. Exposer des endpoints RESTful en lecture seule (GET) sous le préfixe "/api/v1/historique".
 * 2. Appliquer un contrôle d'accès strict basé sur les rôles (RBAC - contrainte CQ2 / RNF2) :
 *    conformément au diagramme de cas d'utilisation Administrateur (Figure 6), seul un utilisateur
 *    authentifié possédant le rôle Keycloak "ADMINISTRATEUR" peut consulter les journaux d'audit.
 */
@RestController // Indique que cette classe expose des endpoints REST retournant directement du JSON
@RequestMapping("/api/v1/historique") // Route de base exposée par ce microservice (et routée par passerelle-api)
@Tag(
        name = "Traçabilité & Audit",
        description = "Endpoints de consultation des journaux d'audit système (réservés aux administrateurs)"
)
public class HistoriqueController {

    // Service métier orchestrant les requêtes de consultation de l'historique
    private final HistoriqueService historiqueService;

    /**
     * Injection explicite du service métier par constructeur.
     *
     * @param historiqueService Service de gestion de l'historique d'audit
     */
    public HistoriqueController(HistoriqueService historiqueService) {
        this.historiqueService = historiqueService;
    }

    /**
     * Endpoint 1 : Liste l'intégralité du journal d'audit de manière paginée.
     * Exemple d'appel : GET /api/v1/historique?page=0&size=20
     *
     * @param page Numéro de la page demandée (indexé à partir de 0)
     * @param size Nombre maximal d'enregistrements par page (20 par défaut)
     * @return Réponse HTTP 200 OK contenant la page de traces triées par date décroissante
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')") // Vérifie la présence de l'autorité ROLE_ADMINISTRATEUR dans le JWT
    @Operation(
            summary = "Lister tout l'historique (paginé)",
            description = "Retourne la liste paginée de toutes les traces d'audit enregistrées, triées de la plus récente à la plus ancienne."
    )
    public ResponseEntity<Page<HistoriqueResponseDTO>> listerTout(
            @Parameter(description = "Numéro de page (commence à 0)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Nombre d'éléments par page") @RequestParam(defaultValue = "20") int size
    ) {
        // Construction de l'objet de pagination Spring Data
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(historiqueService.listerTout(pageable));
    }

    /**
     * Endpoint 2 : Recherche toutes les traces d'audit rattachées à un utilisateur précis.
     * Exemple d'appel : GET /api/v1/historique/utilisateur/1
     *
     * @param utilisateurId Identifiant primaire de l'utilisateur dans PostgreSQL
     * @return Réponse HTTP 200 OK contenant la liste chronologique inversée des actions de l'utilisateur
     */
    @GetMapping("/utilisateur/{utilisateurId}")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Operation(
            summary = "Rechercher par utilisateur",
            description = "Retourne toutes les traces d'audit rattachées à l'identifiant d'un utilisateur spécifique."
    )
    public ResponseEntity<List<HistoriqueResponseDTO>> rechercherParUtilisateur(
            @Parameter(description = "Identifiant primaire de l'utilisateur") @PathVariable Integer utilisateurId
    ) {
        return ResponseEntity.ok(historiqueService.rechercherParUtilisateur(utilisateurId));
    }

    /**
     * Endpoint 3 : Filtre les traces d'audit selon le code normalisé de l'action exécutée.
     * Exemple d'appel : GET /api/v1/historique/action/CREATION_UTILISATEUR
     *
     * @param action Code normalisé de l'action métier
     * @return Réponse HTTP 200 OK contenant les traces correspondant à cette action
     */
    @GetMapping("/action/{action}")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Operation(
            summary = "Rechercher par type d'action",
            description = "Filtre les journaux d'audit selon un code d'action métier précis (ex : CREATION_UTILISATEUR)."
    )
    public ResponseEntity<List<HistoriqueResponseDTO>> rechercherParAction(
            @Parameter(description = "Code normalisé de l'action") @PathVariable String action
    ) {
        return ResponseEntity.ok(historiqueService.rechercherParAction(action));
    }

    /**
     * Endpoint 4 : Recherche les traces d'audit survenues entre deux dates/heures ISO-8601.
     * Exemple d'appel : GET /api/v1/historique/periode?debut=2026-12-01T00:00:00&fin=2026-12-31T23:59:59
     *
     * @param debut Date/heure de début de la plage de recherche (format ISO : yyyy-MM-dd'T'HH:mm:ss)
     * @param fin   Date/heure de fin de la plage de recherche (format ISO : yyyy-MM-dd'T'HH:mm:ss)
     * @return Réponse HTTP 200 OK contenant les traces enregistrées durant cette période
     */
    @GetMapping("/periode")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Operation(
            summary = "Rechercher sur une période",
            description = "Retourne les traces d'audit comprises entre deux horodatages ISO-8601."
    )
    public ResponseEntity<List<HistoriqueResponseDTO>> rechercherParPeriode(
            @Parameter(description = "Date/heure de début (ex : 2026-12-01T00:00:00)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
            @Parameter(description = "Date/heure de fin (ex : 2026-12-31T23:59:59)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin
    ) {
        return ResponseEntity.ok(historiqueService.rechercherParPeriode(debut, fin));
    }
}