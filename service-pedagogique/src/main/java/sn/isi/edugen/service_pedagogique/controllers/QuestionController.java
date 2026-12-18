package sn.isi.edugen.service_pedagogique.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sn.isi.edugen.service_pedagogique.dtos.QuestionDTO;
import sn.isi.edugen.service_pedagogique.services.QuestionService;

import java.util.List;

/**
 * Contrôleur REST dédié à la gestion des questions rattachées à un quiz.
 */
@RestController // Déclare un contrôleur REST sérialisant les réponses en JSON
@RequestMapping("/api/questions") // Préfixe commun pour les routes de gestion des questions
public class QuestionController {

    /** Service métier chargé de la gestion des questions. */
    private final QuestionService questionService;

    /**
     * Injection par constructeur du {@link QuestionService}.
     *
     * @param questionService service métier des questions
     */
    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    /**
     * Ajoute une nouvelle question à un quiz existant.
     *
     * @param quizId identifiant du quiz parent
     * @param dto    données validées de la question
     * @return réponse HTTP 201 Created contenant la question créée
     */
    @PostMapping("/quiz/{quizId}")
    public ResponseEntity<QuestionDTO> create(
            @PathVariable Long quizId,
            @Valid @RequestBody QuestionDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(questionService.create(quizId, dto)); // Retourne HTTP 201
    }

    /**
     * Récupère une question par son identifiant.
     *
     * @param id identifiant unique de la question
     * @return réponse HTTP 200 OK avec le DTO correspondant
     */
    @GetMapping("/{id}")
    public ResponseEntity<QuestionDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(questionService.getById(id));
    }

    /**
     * Récupère toutes les questions d'un quiz, triées par ordre d'affichage.
     *
     * @param quizId identifiant du quiz
     * @return liste ordonnée des DTOs de questions
     */
    @GetMapping("/quiz/{quizId}")
    public ResponseEntity<List<QuestionDTO>> getByQuizId(@PathVariable Long quizId) {
        return ResponseEntity.ok(questionService.getByQuizId(quizId));
    }

    /**
     * Met à jour une question existante.
     *
     * @param id  identifiant de la question à modifier
     * @param dto nouvelles données validées
     * @return réponse HTTP 200 OK avec la question mise à jour
     */
    @PutMapping("/{id}")
    public ResponseEntity<QuestionDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody QuestionDTO dto) {
        return ResponseEntity.ok(questionService.update(id, dto));
    }

    /**
     * Supprime une question par son identifiant.
     *
     * @param id identifiant de la question à supprimer
     * @return réponse HTTP 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        questionService.delete(id);
        return ResponseEntity.noContent().build(); // Retourne HTTP 204
    }
}