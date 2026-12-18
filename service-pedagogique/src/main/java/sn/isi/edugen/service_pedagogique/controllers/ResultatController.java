package sn.isi.edugen.service_pedagogique.controllers;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sn.isi.edugen.service_pedagogique.dtos.ResultatDTO;
import sn.isi.edugen.service_pedagogique.services.ResultatService;

import java.util.List;

/**
 * Contrôleur REST gérant l'enregistrement et la consultation des résultats d'évaluation (F12).
 */
@RestController
@RequestMapping("/api/resultats")
public class ResultatController {

    /** Service métier chargé de la gestion des résultats de quiz. */
    private final ResultatService resultatService;

    public ResultatController(ResultatService resultatService) {
        this.resultatService = resultatService;
    }

    /**
     * Enregistre le résultat d'une tentative de quiz avec le détail des réponses.
     *
     * @param dto données validées du résultat
     * @return réponse HTTP 201 Created contenant le résultat sauvegardé
     */
    @PostMapping
    public ResponseEntity<ResultatDTO> create(@Valid @RequestBody ResultatDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(resultatService.create(dto));
    }

    /**
     * Récupère un résultat par son identifiant.
     *
     * @param id identifiant unique du résultat
     * @return réponse HTTP 200 OK avec le DTO complet
     */
    @GetMapping("/{id}")
    public ResponseEntity<ResultatDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(resultatService.getById(id));
    }

    /**
     * Récupère l'historique paginé des résultats d'un apprenant.
     *
     * @param utilisateurId identifiant de l'apprenant
     * @param pageable      paramètres de pagination
     * @return page de DTOs
     */
    @GetMapping("/utilisateur/{utilisateurId}")
    public ResponseEntity<Page<ResultatDTO>> getByUtilisateurId(
            @PathVariable Long utilisateurId,
            Pageable pageable) {
        return ResponseEntity.ok(resultatService.getByUtilisateurId(utilisateurId, pageable));
    }

    /**
     * Récupère toutes les tentatives d'un apprenant sur un quiz précis.
     *
     * @param utilisateurId identifiant de l'apprenant
     * @param quizId        identifiant du quiz
     * @return liste des résultats correspondants
     */
    @GetMapping("/utilisateur/{utilisateurId}/quiz/{quizId}")
    public ResponseEntity<List<ResultatDTO>> getByUtilisateurAndQuiz(
            @PathVariable Long utilisateurId,
            @PathVariable Long quizId) {
        return ResponseEntity.ok(resultatService.getByUtilisateurAndQuiz(utilisateurId, quizId));
    }

    /**
     * Récupère tous les résultats enregistrés pour un quiz donné.
     *
     * @param quizId identifiant du quiz
     * @return liste des résultats
     */
    @GetMapping("/quiz/{quizId}")
    public ResponseEntity<List<ResultatDTO>> getByQuizId(@PathVariable Long quizId) {
        return ResponseEntity.ok(resultatService.getByQuizId(quizId));
    }
}