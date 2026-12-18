package sn.isi.edugen.service_pedagogique.controllers;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sn.isi.edugen.service_pedagogique.dtos.RessourcePedagogiqueRequestDTO;
import sn.isi.edugen.service_pedagogique.dtos.RessourcePedagogiqueResponseDTO;
import sn.isi.edugen.service_pedagogique.services.RessourcePedagogiqueService;

import java.util.List;

/**
 * Contrôleur REST exposant les opérations CRUD sur les ressources pédagogiques (F3)
 * ainsi que la mise à jour du statut d'indexation par le service RAG (F4).
 */
@RestController // Indique que cette classe expose des endpoints REST sérialisés en JSON
@RequestMapping("/api/ressources") // Préfixe commun pour toutes les routes de ce contrôleur
public class RessourcePedagogiqueController {

    /** Service métier chargé de la gestion des ressources pédagogiques. */
    private final RessourcePedagogiqueService ressourceService;

    /**
     * Injection par constructeur du {@link RessourcePedagogiqueService}.
     *
     * @param ressourceService service métier
     */
    public RessourcePedagogiqueController(RessourcePedagogiqueService ressourceService) {
        this.ressourceService = ressourceService;
    }

    /**
     * Crée une nouvelle ressource pédagogique.
     *
     * @param requestDTO données validées de la ressource à enregistrer
     * @return réponse HTTP 201 Created contenant le DTO de la ressource créée
     */
    @PostMapping
    public ResponseEntity<RessourcePedagogiqueResponseDTO> create(
            @Valid @RequestBody RessourcePedagogiqueRequestDTO requestDTO) {
        RessourcePedagogiqueResponseDTO created = ressourceService.create(requestDTO); // Délègue au service
        return ResponseEntity.status(HttpStatus.CREATED).body(created);               // Retourne HTTP 201
    }

    /**
     * Récupère une ressource pédagogique par son identifiant.
     *
     * @param id identifiant unique de la ressource
     * @return réponse HTTP 200 OK avec le DTO correspondant
     */
    @GetMapping("/{id}")
    public ResponseEntity<RessourcePedagogiqueResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ressourceService.getById(id)); // Retourne HTTP 200
    }

    /**
     * Liste toutes les ressources pédagogiques de manière paginée.
     *
     * @param pageable paramètres de pagination (ex: ?page=0&size=10&sort=dateDepot,desc)
     * @return réponse HTTP 200 OK contenant la page de DTOs
     */
    @GetMapping
    public ResponseEntity<Page<RessourcePedagogiqueResponseDTO>> getAll(Pageable pageable) {
        return ResponseEntity.ok(ressourceService.getAll(pageable));
    }

    /**
     * Récupère toutes les ressources rattachées à une matière donnée.
     *
     * @param matiereId identifiant de la matière
     * @return réponse HTTP 200 OK avec la liste des DTOs
     */
    @GetMapping("/matiere/{matiereId}")
    public ResponseEntity<List<RessourcePedagogiqueResponseDTO>> getByMatiereId(
            @PathVariable Long matiereId) {
        return ResponseEntity.ok(ressourceService.getByMatiereId(matiereId));
    }

    /**
     * Met à jour les informations d'une ressource pédagogique existante.
     *
     * @param id         identifiant de la ressource à modifier
     * @param requestDTO nouvelles données validées
     * @return réponse HTTP 200 OK avec le DTO mis à jour
     */
    @PutMapping("/{id}")
    public ResponseEntity<RessourcePedagogiqueResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody RessourcePedagogiqueRequestDTO requestDTO) {
        return ResponseEntity.ok(ressourceService.update(id, requestDTO));
    }

    /**
     * Met à jour le statut d'indexation RAG d'une ressource (EN_ATTENTE, INDEXEE, ERREUR).
     *
     * @param id     identifiant de la ressource
     * @param statut nouveau statut d'indexation
     * @return réponse HTTP 200 OK avec le DTO mis à jour
     */
    @PatchMapping("/{id}/statut-indexation")
    public ResponseEntity<RessourcePedagogiqueResponseDTO> updateStatutIndexation(
            @PathVariable Long id,
            @RequestParam String statut) {
        return ResponseEntity.ok(ressourceService.updateStatutIndexation(id, statut));
    }

    /**
     * Supprime une ressource pédagogique par son identifiant.
     *
     * @param id identifiant de la ressource à supprimer
     * @return réponse HTTP 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ressourceService.delete(id);               // Supprime via le service
        return ResponseEntity.noContent().build(); // Retourne HTTP 204
    }
}