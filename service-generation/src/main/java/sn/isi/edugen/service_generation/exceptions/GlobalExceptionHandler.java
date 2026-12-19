package sn.isi.edugen.service_generation.exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Gestionnaire global d'exceptions pour les contrôleurs REST de {@code service-generation}.
 *
 * <p>Intercepte les exceptions métier et techniques afin de retourner systématiquement
 * une réponse JSON structurée, lisible et sécurisée (sans exposer de trace interne de la JVM
 * ni de détails sensibles côté serveur).</p>
 *
 * <p>Correspondance avec le mémoire :</p>
 * <ul>
 *     <li><b>CQ3 :</b> Gestion contrôlée des erreurs de génération IA.</li>
 *     <li><b>CQ8 :</b> Maintenabilité grâce à une gestion centralisée des erreurs API REST.</li>
 * </ul>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Gère les erreurs de communication avec le microservice {@code service-rag}.
     * Retourne un statut HTTP {@code 502 Bad Gateway}.
     *
     * @param ex l'exception {@link RagServiceException} interceptée
     * @return une réponse JSON contenant l'horodatage, le code HTTP et le message d'erreur
     */
    @ExceptionHandler(RagServiceException.class)
    public ResponseEntity<Map<String, Object>> handleRagServiceException(RagServiceException ex) {
        log.error("Erreur de communication avec service-rag", ex);
        Map<String, Object> body = buildErrorBody(
                HttpStatus.BAD_GATEWAY,
                "Erreur du service RAG",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(body);
    }

    /**
     * Gère les erreurs de génération auprès du modèle de langage (Ollama) ou de validation
     * du schéma JSON après épuisement des tentatives (CQ3).
     * Retourne un statut HTTP {@code 500 Internal Server Error}.
     *
     * @param ex l'exception {@link LlmGenerationException} interceptée
     * @return une réponse JSON contenant l'horodatage, le code HTTP et le message d'erreur
     */
    @ExceptionHandler(LlmGenerationException.class)
    public ResponseEntity<Map<String, Object>> handleLlmGenerationException(LlmGenerationException ex) {
        log.error("Erreur de génération IA", ex);
        Map<String, Object> body = buildErrorBody(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erreur de génération IA",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    /**
     * Gère les erreurs de validation des DTO annotés avec {@code @Valid}.
     * Retourne un statut HTTP {@code 400 Bad Request} avec le détail par champ.
     *
     * @param ex l'exception {@link MethodArgumentNotValidException} levée par Spring Validation
     * @return une réponse JSON détaillant les champs invalides
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> erreursChamps = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            erreursChamps.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        Map<String, Object> body = buildErrorBody(
                HttpStatus.BAD_REQUEST,
                "Validation des données échouée",
                "Un ou plusieurs champs de la requête sont invalides."
        );
        body.put("erreurs", erreursChamps);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * Filet de sécurité pour toute autre exception non prévue.
     * La cause est journalisée côté serveur, mais jamais exposée au client.
     *
     * @param ex l'exception générique interceptée
     * @return une réponse JSON HTTP {@code 500 Internal Server Error}
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        log.error("Erreur inattendue", ex);
        Map<String, Object> body = buildErrorBody(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erreur interne du serveur",
                "Une erreur inattendue est survenue lors du traitement de la demande."
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    /**
     * Méthode utilitaire interne permettant de standardiser le format JSON des réponses d'erreur.
     *
     * @param status  le statut HTTP retourné
     * @param error   le libellé court de la catégorie d'erreur
     * @param message le message explicatif destiné au client
     * @return une {@link Map} prête à être sérialisée en JSON par Jackson
     */
    private Map<String, Object> buildErrorBody(HttpStatus status, String error, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", error);
        body.put("message", message);
        return body;
    }
}