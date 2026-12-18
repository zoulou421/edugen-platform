package sn.isi.edugen.service_pedagogique.exceptions;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Objet de réponse JSON standardisé renvoyé par {@link GlobalExceptionHandler}
 * lorsqu'une erreur survient dans l'API REST de {@code service-pedagogique}.
 */
public class ErrorResponse {

    /** Horodatage exact de l'erreur. */
    private LocalDateTime timestamp;

    /** Code de statut HTTP (ex: 400, 404, 409, 500). */
    private int status;

    /** Libellé standard de l'erreur HTTP (ex: "Not Found", "Bad Request"). */
    private String error;

    /** Message détaillé et lisible expliquant la cause de l'erreur. */
    private String message;

    /** Chemin de l'endpoint REST qui a déclenché l'erreur. */
    private String path;

    /** Détails des erreurs de validation par champ (optionnel, utilisé pour HTTP 400). */
    private Map<String, String> validationErrors;

    /** Constructeur par défaut. */
    public ErrorResponse() {
    }

    /**
     * Constructeur complet sans erreurs de validation par champ.
     *
     * @param status  code HTTP
     * @param error   libellé HTTP
     * @param message message explicatif
     * @param path    URI appelée
     */
    public ErrorResponse(int status, String error, String message, String path) {
        this.timestamp = LocalDateTime.now(); // Renseigne automatiquement la date/heure courante
        this.status = status;                 // Code numérique HTTP
        this.error = error;                   // Libellé court HTTP
        this.message = message;               // Message détaillé
        this.path = path;                     // Chemin de la requête
    }

    // ==================== GETTERS & SETTERS ====================

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public Map<String, String> getValidationErrors() { return validationErrors; }
    public void setValidationErrors(Map<String, String> validationErrors) { this.validationErrors = validationErrors; }
}