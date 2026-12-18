package sn.isi.edugen.service_pedagogique.exceptions;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Gestionnaire global des exceptions pour tous les contrôleurs REST de {@code service-pedagogique}.
 * <p>
 * Intercepte les exceptions métier, techniques et de validation Bean Validation ({@code @Valid})
 * afin de retourner un objet {@link ErrorResponse} cohérent et exploitable par le frontend Angular.
 * </p>
 */
@RestControllerAdvice // Applique cet intercepteur à l'ensemble des @RestController du microservice
public class GlobalExceptionHandler {

    /**
     * Gère les ressources introuvables (HTTP 404 Not Found).
     *
     * @param ex      exception levée par la couche service
     * @param request requête HTTP à l'origine de l'appel
     * @return réponse HTTP 404 contenant l'objet {@link ErrorResponse}
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),            // Code 404
                HttpStatus.NOT_FOUND.getReasonPhrase(),  // "Not Found"
                ex.getMessage(),                         // Message précis de la ressource manquante
                request.getRequestURI()                  // URL appelée
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * Gère les violations de règles métier (HTTP 400 Bad Request).
     *
     * @param ex      exception métier levée par la couche service
     * @param request requête HTTP à l'origine de l'appel
     * @return réponse HTTP 400 contenant l'objet {@link ErrorResponse}
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            BusinessException ex,
            HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),           // Code 400
                HttpStatus.BAD_REQUEST.getReasonPhrase(), // "Bad Request"
                ex.getMessage(),                          // Explication de la règle métier
                request.getRequestURI()                   // URL appelée
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Gère les erreurs de validation des DTOs annotés avec {@code @Valid} (HTTP 400).
     * Regroupe chaque champ invalide avec son message d'erreur dans {@code validationErrors}.
     *
     * @param ex      exception déclenchée par Spring Validation
     * @param request requête HTTP à l'origine de l'appel
     * @return réponse HTTP 400 détaillée champ par champ
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        Map<String, String> fieldErrors = new HashMap<>(); // Dictionnaire champ -> message d'erreur
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        ErrorResponse error = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),           // Code 400
                HttpStatus.BAD_REQUEST.getReasonPhrase(), // "Bad Request"
                "Erreur de validation des données envoyées.",
                request.getRequestURI()                   // URL appelée
        );
        error.setValidationErrors(fieldErrors);           // Ajoute la map détaillée des champs invalides
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Filet de sécurité pour toute exception non prévue (HTTP 500 Internal Server Error).
     *
     * @param ex      exception générique interceptée
     * @param request requête HTTP à l'origine de l'appel
     * @return réponse HTTP 500 sans exposer la stacktrace interne
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex,
            HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),           // Code 500
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(), // "Internal Server Error"
                "Une erreur interne inattendue est survenue : " + ex.getMessage(),
                request.getRequestURI()                             // URL appelée
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}