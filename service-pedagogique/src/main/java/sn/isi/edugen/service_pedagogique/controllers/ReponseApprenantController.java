package sn.isi.edugen.service_pedagogique.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sn.isi.edugen.service_pedagogique.dtos.ReponseApprenantDTO;
import sn.isi.edugen.service_pedagogique.services.ReponseApprenantService;

import java.util.List;

/**
 * Contrôleur REST dédié à la consultation des réponses détaillées soumises par un apprenant (F12).
 */
@RestController
@RequestMapping("/api/reponses-apprenant")
public class ReponseApprenantController {

    /** Service métier de consultation des réponses détaillées. */
    private final ReponseApprenantService reponseApprenantService;

    public ReponseApprenantController(ReponseApprenantService reponseApprenantService) {
        this.reponseApprenantService = reponseApprenantService;
    }

    /**
     * Récupère une réponse d'apprenant par son identifiant.
     *
     * @param id identifiant unique de la réponse
     * @return réponse HTTP 200 OK avec le DTO correspondant
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReponseApprenantDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(reponseApprenantService.getById(id));
    }

    /**
     * Récupère toutes les réponses détaillées associées à un résultat global.
     *
     * @param resultatId identifiant du résultat
     * @return liste des DTOs de réponses de l'apprenant
     */
    @GetMapping("/resultat/{resultatId}")
    public ResponseEntity<List<ReponseApprenantDTO>> getByResultatId(@PathVariable Long resultatId) {
        return ResponseEntity.ok(reponseApprenantService.getByResultatId(resultatId));
    }
}