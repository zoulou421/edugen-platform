package sn.isi.edugen.service_generation.controllers;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sn.isi.edugen.service_generation.dtos.ConfigurationMoteurIaDto;
import sn.isi.edugen.service_generation.services.ConfigurationMoteurIaService;

/**
 * Contrôleur REST exposant la gestion de la configuration du moteur d'intelligence artificielle.
 *
 * <p>Correspondance avec la conception du mémoire :
 * <ul>
 *     <li><b>Fonctionnalité couverte :</b> F15 (Configurer le moteur d'intelligence artificielle).</li>
 *     <li><b>Table associée :</b> {@code configuration_moteur_ia} (Figure 10 &amp; Tableau 27.1).</li>
 *     <li><b>Acteur principal :</b> Administrateur (via la passerelle API Gateway).</li>
 * </ul>
 * </p>
 */
@RestController
@RequestMapping("/api/v1/generation/configuration")
public class ConfigurationMoteurIaController {

    private final ConfigurationMoteurIaService configurationService;

    /**
     * Injection de dépendances par constructeur (Java 21 pur, sans Lombok).
     *
     * @param configurationService service métier de gestion de la configuration IA (F15)
     */
    public ConfigurationMoteurIaController(ConfigurationMoteurIaService configurationService) {
        this.configurationService = configurationService;
    }

    /**
     * Récupère la configuration active la plus récente du moteur d'IA.
     *
     * <p>Endpoint : {@code GET /api/v1/generation/configuration}</p>
     *
     * @return HTTP {@code 200 OK} avec le {@link ConfigurationMoteurIaDto} actif
     */
    @GetMapping
    public ResponseEntity<ConfigurationMoteurIaDto> getConfigurationActive() {
        ConfigurationMoteurIaDto configuration = configurationService.getConfigurationActive();
        return ResponseEntity.ok(configuration);
    }

    /**
     * Enregistre ou met à jour la configuration du moteur d'IA.
     *
     * <p>Endpoint : {@code PUT /api/v1/generation/configuration}</p>
     *
     * <p>L'annotation {@code @Valid} déclenche la validation des contraintes définies dans
     * {@link ConfigurationMoteurIaDto}. En cas d'erreur, {@code GlobalExceptionHandler}
     * retourne automatiquement un statut {@code 400 Bad Request} structuré.</p>
     *
     * @param dto les nouveaux paramètres du moteur d'IA (Tableau 27.1)
     * @return HTTP {@code 200 OK} avec la configuration persistée et horodatée
     */
    @PutMapping
    public ResponseEntity<ConfigurationMoteurIaDto> sauvegarderConfiguration(
            @Valid @RequestBody ConfigurationMoteurIaDto dto) {
        ConfigurationMoteurIaDto sauvegardee = configurationService.sauvegarderConfiguration(dto);
        return ResponseEntity.ok(sauvegardee);
    }
}