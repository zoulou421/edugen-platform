package sn.isi.edugen.service_pedagogique.controllers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sn.isi.edugen.service_pedagogique.dtos.ContenuGenereResponseDTO;
import sn.isi.edugen.service_pedagogique.services.ContenuGenereService;

import java.util.List;

/**
 * Contrôleur REST polymorphique pour consulter et publier l'ensemble des contenus générés
 * ({@code Cours} et {@code Quiz}) tout au long de leur cycle de vie (F10, F11, F17).
 */
@RestController
@RequestMapping("/api/contenus")
public class ContenuGenereController {

    /** Service métier gérant les contenus générés. */
    private final ContenuGenereService contenuService;

    public ContenuGenereController(ContenuGenereService contenuService) {
        this.contenuService = contenuService;
    }

    /**
     * Récupère un contenu généré par son identifiant.
     *
     * @param id identifiant du contenu
     * @return réponse HTTP 200 OK avec le DTO générique
     */
    @GetMapping("/{id}")
    public ResponseEntity<ContenuGenereResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(contenuService.getById(id));
    }

    /**
     * Liste de manière paginée les contenus générés selon leur statut (GENERE, VALIDE, REJETE, PUBLIE).
     *
     * @param statut   statut recherché
     * @param pageable paramètres de pagination
     * @return page de DTOs
     */
    @GetMapping("/statut/{statut}")
    public ResponseEntity<Page<ContenuGenereResponseDTO>> getByStatut(
            @PathVariable String statut,
            Pageable pageable) {
        return ResponseEntity.ok(contenuService.getByStatut(statut, pageable));
    }

    /**
     * Récupère les contenus d'une matière filtrés par statut (ex: PUBLIE pour les apprenants).
     *
     * @param matiereId identifiant de la matière
     * @param statut    statut du contenu
     * @return liste des DTOs correspondants
     */
    @GetMapping("/matiere/{matiereId}/statut/{statut}")
    public ResponseEntity<List<ContenuGenereResponseDTO>> getByMatiereAndStatut(
            @PathVariable Long matiereId,
            @PathVariable String statut) {
        return ResponseEntity.ok(contenuService.getByMatiereAndStatut(matiereId, statut));
    }

    /**
     * Récupère l'historique paginé des contenus générés pour un utilisateur donné.
     *
     * @param utilisateurId identifiant de l'utilisateur
     * @param pageable      paramètres de pagination
     * @return page de DTOs
     */
    @GetMapping("/utilisateur/{utilisateurId}")
    public ResponseEntity<Page<ContenuGenereResponseDTO>> getByUtilisateur(
            @PathVariable Long utilisateurId,
            Pageable pageable) {
        return ResponseEntity.ok(contenuService.getByUtilisateur(utilisateurId, pageable));
    }

    /**
     * Publie officiellement un contenu déjà validé (Fonctionnalité F17).
     *
     * @param id identifiant du contenu à publier
     * @return réponse HTTP 200 OK avec le contenu passé au statut PUBLIE
     */
    @PatchMapping("/{id}/publier")
    public ResponseEntity<ContenuGenereResponseDTO> publier(@PathVariable Long id) {
        return ResponseEntity.ok(contenuService.publier(id));
    }
}