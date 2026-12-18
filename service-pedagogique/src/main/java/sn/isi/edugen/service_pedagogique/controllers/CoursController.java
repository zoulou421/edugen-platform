package sn.isi.edugen.service_pedagogique.controllers;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sn.isi.edugen.service_pedagogique.dtos.CoursDTO;
import sn.isi.edugen.service_pedagogique.services.CoursService;

import java.util.List;

/**
 * Contrôleur REST dédié à la gestion et à la consultation des cours générés par l'IA (F8, F11).
 */
@RestController
@RequestMapping("/api/cours")
public class CoursController {

    /** Service métier chargé de la gestion des cours. */
    private final CoursService coursService;

    public CoursController(CoursService coursService) {
        this.coursService = coursService;
    }

    /**
     * Enregistre un nouveau cours généré.
     *
     * @param dto données validées du cours
     * @return réponse HTTP 201 Created avec le DTO sauvegardé
     */
    @PostMapping
    public ResponseEntity<CoursDTO> create(@Valid @RequestBody CoursDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(coursService.create(dto));
    }

    /**
     * Récupère un cours par son identifiant.
     *
     * @param id identifiant du cours
     * @return réponse HTTP 200 OK avec le DTO du cours
     */
    @GetMapping("/{id}")
    public ResponseEntity<CoursDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(coursService.getById(id));
    }

    /**
     * Liste tous les cours de manière paginée.
     *
     * @param pageable paramètres de pagination
     * @return page de DTOs
     */
    @GetMapping
    public ResponseEntity<Page<CoursDTO>> getAll(Pageable pageable) {
        return ResponseEntity.ok(coursService.getAll(pageable));
    }

    /**
     * Récupère tous les cours associés à une matière.
     *
     * @param matiereId identifiant de la matière
     * @return liste des DTOs de cours
     */
    @GetMapping("/matiere/{matiereId}")
    public ResponseEntity<List<CoursDTO>> getByMatiereId(@PathVariable Long matiereId) {
        return ResponseEntity.ok(coursService.getByMatiereId(matiereId));
    }

    /**
     * Récupère de manière paginée les cours d'une matière selon leur statut (ex: PUBLIE).
     *
     * @param matiereId identifiant de la matière
     * @param statut    statut du cours
     * @param pageable  paramètres de pagination
     * @return page de DTOs
     */
    @GetMapping("/matiere/{matiereId}/statut/{statut}")
    public ResponseEntity<Page<CoursDTO>> getByMatiereAndStatut(
            @PathVariable Long matiereId,
            @PathVariable String statut,
            Pageable pageable) {
        return ResponseEntity.ok(coursService.getByMatiereAndStatut(matiereId, statut, pageable));
    }

    /**
     * Met à jour un cours existant.
     *
     * @param id  identifiant du cours à modifier
     * @param dto nouvelles données validées
     * @return réponse HTTP 200 OK avec le DTO mis à jour
     */
    @PutMapping("/{id}")
    public ResponseEntity<CoursDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody CoursDTO dto) {
        return ResponseEntity.ok(coursService.update(id, dto));
    }

    /**
     * Supprime un cours par son identifiant.
     *
     * @param id identifiant du cours à supprimer
     * @return réponse HTTP 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        coursService.delete(id);
        return ResponseEntity.noContent().build();
    }
}