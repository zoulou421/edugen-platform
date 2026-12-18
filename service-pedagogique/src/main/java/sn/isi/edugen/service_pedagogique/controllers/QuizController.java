package sn.isi.edugen.service_pedagogique.controllers;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sn.isi.edugen.service_pedagogique.dtos.QuizDTO;
import sn.isi.edugen.service_pedagogique.services.QuizService;

import java.util.List;

/**
 * Contrôleur REST dédié à la gestion des quiz et évaluations (F9, F12).
 */
@RestController
@RequestMapping("/api/quiz")
public class QuizController {

    /** Service métier chargé de la gestion des quiz. */
    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    /**
     * Enregistre un nouveau quiz (avec ses questions et réponses en cascade).
     *
     * @param dto données validées du quiz
     * @return réponse HTTP 201 Created avec le DTO du quiz sauvegardé
     */
    @PostMapping
    public ResponseEntity<QuizDTO> create(@Valid @RequestBody QuizDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(quizService.create(dto));
    }

    /**
     * Récupère un quiz par son identifiant (incluant ses questions et propositions).
     *
     * @param id identifiant du quiz
     * @return réponse HTTP 200 OK avec le DTO complet
     */
    @GetMapping("/{id}")
    public ResponseEntity<QuizDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(quizService.getById(id));
    }

    /**
     * Liste tous les quiz de manière paginée.
     *
     * @param pageable paramètres de pagination
     * @return page de DTOs
     */
    @GetMapping
    public ResponseEntity<Page<QuizDTO>> getAll(Pageable pageable) {
        return ResponseEntity.ok(quizService.getAll(pageable));
    }

    /**
     * Récupère tous les quiz associés à une matière.
     *
     * @param matiereId identifiant de la matière
     * @return liste des DTOs de quiz
     */
    @GetMapping("/matiere/{matiereId}")
    public ResponseEntity<List<QuizDTO>> getByMatiereId(@PathVariable Long matiereId) {
        return ResponseEntity.ok(quizService.getByMatiereId(matiereId));
    }

    /**
     * Récupère de manière paginée les quiz d'une matière selon leur statut.
     *
     * @param matiereId identifiant de la matière
     * @param statut    statut du quiz
     * @param pageable  paramètres de pagination
     * @return page de DTOs
     */
    @GetMapping("/matiere/{matiereId}/statut/{statut}")
    public ResponseEntity<Page<QuizDTO>> getByMatiereAndStatut(
            @PathVariable Long matiereId,
            @PathVariable String statut,
            Pageable pageable) {
        return ResponseEntity.ok(quizService.getByMatiereAndStatut(matiereId, statut, pageable));
    }

    /**
     * Supprime un quiz par son identifiant.
     *
     * @param id identifiant du quiz à supprimer
     * @return réponse HTTP 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        quizService.delete(id);
        return ResponseEntity.noContent().build();
    }
}