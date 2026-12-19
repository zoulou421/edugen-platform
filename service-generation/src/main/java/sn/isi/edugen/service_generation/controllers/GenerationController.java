package sn.isi.edugen.service_generation.controllers;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sn.isi.edugen.service_generation.dtos.GenerationRequestDto;
import sn.isi.edugen.service_generation.dtos.GenerationResponseDto;
import sn.isi.edugen.service_generation.services.GenerationService;

/**
 * Contrôleur REST exposant les fonctionnalités de génération pédagogique assistée par IA (RAG).
 *
 * <p>Correspondance avec la conception du mémoire :
 * <ul>
 *     <li><b>F7 :</b> Poser une question en langage naturel pour obtenir une réponse contextualisée.</li>
 *     <li><b>F8 :</b> Générer un cours personnalisé structuré à partir des extraits du corpus.</li>
 *     <li><b>CQ3 &amp; section 3.2.2.5 :</b> Retourne un JSON strictement conforme au schéma attendu
 *     (ou {@code statut = "insuffisant"}).</li>
 * </ul>
 * </p>
 */
@RestController
@RequestMapping("/api/v1/generation")
public class GenerationController {

    private final GenerationService generationService;

    /**
     * Injection de dépendances par constructeur (Java 21 pur, sans Lombok).
     *
     * @param generationService service métier orchestrant la génération RAG (F7 / F8)
     */
    public GenerationController(GenerationService generationService) {
        this.generationService = generationService;
    }

    /**
     * Génère une réponse contextualisée à une question en langage naturel (<b>F7</b>).
     *
     * <p>Endpoint : {@code POST /api/v1/generation/reponse}</p>
     *
     * @param request la requête validée contenant l'utilisateur, la matière (optionnelle) et la question
     * @return HTTP {@code 200 OK} avec le {@link GenerationResponseDto} conforme au schéma F7
     */
    @PostMapping("/reponse")
    public ResponseEntity<GenerationResponseDto> genererReponse(
            @Valid @RequestBody GenerationRequestDto request) {
        GenerationResponseDto response = generationService.genererReponse(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Génère un cours personnalisé structuré à partir du corpus pédagogique (<b>F8</b>).
     *
     * <p>Endpoint : {@code POST /api/v1/generation/cours}</p>
     *
     * @param request la requête validée contenant l'utilisateur, la matière, la consigne et le niveau
     * @return HTTP {@code 200 OK} avec le {@link GenerationResponseDto} conforme au schéma F8
     */
    @PostMapping("/cours")
    public ResponseEntity<GenerationResponseDto> genererCours(
            @Valid @RequestBody GenerationRequestDto request) {
        GenerationResponseDto response = generationService.genererCours(request);
        return ResponseEntity.ok(response);
    }
}