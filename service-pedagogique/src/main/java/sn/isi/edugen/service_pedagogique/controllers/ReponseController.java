package sn.isi.edugen.service_pedagogique.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sn.isi.edugen.service_pedagogique.dtos.ReponseDTO;
import sn.isi.edugen.service_pedagogique.services.ReponseService;

import java.util.List;

/**
 * Contrôleur REST dédié à la gestion des propositions de réponse d'une question.
 */
@RestController
@RequestMapping("/api/reponses")
public class ReponseController {

    /** Service métier chargé de la gestion des propositions de réponse. */
    private final ReponseService reponseService;

    public ReponseController(ReponseService reponseService) {
        this.reponseService = reponseService;
    }

    /**
     * Ajoute une nouvelle proposition de réponse à une question existante.
     *
     * @param questionId identifiant de la question parente
     * @param dto        données validées de la réponse
     * @return réponse HTTP 201 Created contenant la réponse créée
     */
    @PostMapping("/question/{questionId}")
    public ResponseEntity<ReponseDTO> create(
            @PathVariable Long questionId,
            @Valid @RequestBody ReponseDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reponseService.create(questionId, dto));
    }

    /**
     * Récupère une proposition de réponse par son identifiant.
     *
     * @param id identifiant unique de la réponse
     * @return réponse HTTP 200 OK avec le DTO correspondant
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(reponseService.getById(id));
    }

    /**
     * Récupère toutes les propositions de réponse rattachées à une question.
     *
     * @param questionId identifiant de la question
     * @return liste des DTOs de réponses
     */
    @GetMapping("/question/{questionId}")
    public ResponseEntity<List<ReponseDTO>> getByQuestionId(@PathVariable Long questionId) {
        return ResponseEntity.ok(reponseService.getByQuestionId(questionId));
    }

    /**
     * Met à jour une proposition de réponse existante.
     *
     * @param id  identifiant de la réponse à modifier
     * @param dto nouvelles données validées
     * @return réponse HTTP 200 OK avec la réponse mise à jour
     */
    @PutMapping("/{id}")
    public ResponseEntity<ReponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody ReponseDTO dto) {
        return ResponseEntity.ok(reponseService.update(id, dto));
    }

    /**
     * Supprime une proposition de réponse par son identifiant.
     *
     * @param id identifiant de la réponse à supprimer
     * @return réponse HTTP 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reponseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
