package sn.isi.edugen.service_pedagogique.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sn.isi.edugen.service_pedagogique.dtos.ValidationRequestDTO;
import sn.isi.edugen.service_pedagogique.dtos.ValidationResponseDTO;
import sn.isi.edugen.service_pedagogique.services.ValidationService;

import java.util.List;

/**
 * Contrôleur REST gérant la validation pédagogique des contenus générés par les enseignants (F10).
 */
@RestController
@RequestMapping("/api/validations")
public class ValidationController {

    /** Service métier de validation pédagogique. */
    private final ValidationService validationService;

    public ValidationController(ValidationService validationService) {
        this.validationService = validationService;
    }

    /**
     * Enregistre une décision pédagogique (VALIDE ou REJETE) sur un contenu généré.
     *
     * @param requestDTO données validées de la décision
     * @return réponse HTTP 201 Created contenant le DTO de la validation enregistrée
     */
    @PostMapping
    public ResponseEntity<ValidationResponseDTO> validerContenu(
            @Valid @RequestBody ValidationRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(validationService.validerContenu(requestDTO));
    }

    /**
     * Récupère l'historique des validations d'un contenu généré.
     *
     * @param contenuId identifiant du contenu généré
     * @return liste des validations triées de la plus récente à la plus ancienne
     */
    @GetMapping("/contenu/{contenuId}")
    public ResponseEntity<List<ValidationResponseDTO>> getByContenuId(@PathVariable Long contenuId) {
        return ResponseEntity.ok(validationService.getByContenuId(contenuId));
    }

    /**
     * Récupère toutes les validations réalisées par un enseignant donné.
     *
     * @param utilisateurId identifiant de l'enseignant
     * @return liste des validations effectuées
     */
    @GetMapping("/enseignant/{utilisateurId}")
    public ResponseEntity<List<ValidationResponseDTO>> getByUtilisateurId(
            @PathVariable Long utilisateurId) {
        return ResponseEntity.ok(validationService.getByUtilisateurId(utilisateurId));
    }
}