package sn.isi.edugen.service_utilisateurs.controllers;


import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import sn.isi.edugen.service_utilisateurs.dtos.UtilisateurRequestDTO;
import sn.isi.edugen.service_utilisateurs.dtos.UtilisateurResponseDTO;
import sn.isi.edugen.service_utilisateurs.services.UtilisateurService;

import java.util.List;

/**
 * Contrôleur REST exposant les opérations CRUD et la synchronisation de profil Keycloak
 * sous le préfixe /api/v1/utilisateurs.
 */
@RestController
@RequestMapping("/api/v1/utilisateurs")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    /**
     * Récupère ou crée automatiquement le profil PostgreSQL de l'utilisateur authentifié via son JWT Keycloak.
     */
    @GetMapping("/me")
    public ResponseEntity<UtilisateurResponseDTO> profilCourant(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(utilisateurService.synchroniserDepuisJwt(jwt));
    }

    @GetMapping
    public ResponseEntity<List<UtilisateurResponseDTO>> listerTous() {
        return ResponseEntity.ok(utilisateurService.listerTous());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UtilisateurResponseDTO> trouverParId(@PathVariable Integer id) {
        return ResponseEntity.ok(utilisateurService.trouverParId(id));
    }

    @PostMapping
    public ResponseEntity<UtilisateurResponseDTO> creer(@Valid @RequestBody UtilisateurRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(utilisateurService.creer(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UtilisateurResponseDTO> mettreAJour(@PathVariable Integer id,
                                                              @Valid @RequestBody UtilisateurRequestDTO dto) {
        return ResponseEntity.ok(utilisateurService.mettreAJour(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Integer id) {
        utilisateurService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
