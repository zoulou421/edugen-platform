package sn.isi.edugen.service_utilisateurs.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import sn.isi.edugen.service_utilisateurs.dtos.ErrorResponseDTO;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Intercepteur global des exceptions REST pour le microservice "service-utilisateurs".
 *
 * Rôle architectural :
 * 1. Centraliser la gestion des erreurs de tous les contrôleurs REST en un seul point
 *    grâce à @RestControllerAdvice (évite de dupliquer des blocs try/catch dans les endpoints).
 * 2. Convertir chaque exception métier ou de validation en une réponse HTTP appropriée
 *    (404 Not Found, 409 Conflict, 400 Bad Request) accompagnée d'un corps JSON normalisé
 *    basé sur le record ErrorResponseDTO.
 */
@RestControllerAdvice // Combine @ControllerAdvice et @ResponseBody : intercepte les exceptions de tous les @RestController et sérialise le retour en JSON
public class GlobalExceptionHandler {

    /**
     * Intercepte l'exception métier ResourceNotFoundException (levée lorsqu'un utilisateur,
     * un rôle ou une matière demandé n'existe pas en base de données).
     *
     * @param ex L'instance de ResourceNotFoundException contenant le message d'erreur
     * @return Une réponse HTTP 404 (Not Found) avec le ErrorResponseDTO correspondant
     */
    @ExceptionHandler(ResourceNotFoundException.class) // Déclenche cette méthode dès qu'une ResourceNotFoundException est levée
    public ResponseEntity<ErrorResponseDTO> handleNotFound(ResourceNotFoundException ex) {
        // Construit une réponse HTTP 404 sans détails de champs supplémentaires (null)
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }

    /**
     * Intercepte l'exception métier DuplicateResourceException (levée lorsqu'une création
     * ou mise à jour viole une règle d'unicité, comme un email ou un keycloakId déjà existant).
     *
     * @param ex L'instance de DuplicateResourceException contenant la description du conflit
     * @return Une réponse HTTP 409 (Conflict) avec le ErrorResponseDTO correspondant
     */
    @ExceptionHandler(DuplicateResourceException.class) // Déclenche cette méthode dès qu'une DuplicateResourceException est levée
    public ResponseEntity<ErrorResponseDTO> handleDuplicate(DuplicateResourceException ex) {
        // Construit une réponse HTTP 409 indiquant un conflit avec l'état actuel de la base
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage(), null);
    }

    /**
     * Intercepte l'exception MethodArgumentNotValidException levée automatiquement par Spring
     * lorsqu'un DTO annoté avec @Valid (ex : UtilisateurRequestDTO) échoue aux contraintes
     * Jakarta Bean Validation (@NotBlank, @Email, @Size).
     *
     * @param ex L'exception contenant la liste complète des erreurs de validation détectées
     * @return Une réponse HTTP 400 (Bad Request) incluant le détail champ par champ dans "details"
     */
    @ExceptionHandler(MethodArgumentNotValidException.class) // Déclenche cette méthode lors d'un échec de validation @Valid
    public ResponseEntity<ErrorResponseDTO> handleValidation(MethodArgumentNotValidException ex) {
        // Dictionnaire destiné à associer chaque nom de champ fautif à son message d'erreur explicite
        Map<String, String> erreurs = new HashMap<>();

        // Parcourt toutes les erreurs de champs contenues dans le résultat de liaison (BindingResult)
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            // Exemple d'entrée ajoutée : "email" -> "Le format de l'adresse email est invalide"
            erreurs.put(error.getField(), error.getDefaultMessage());
        }

        // Retourne une réponse HTTP 400 avec le message global et la map détaillée des erreurs par champ
        return buildResponse(HttpStatus.BAD_REQUEST, "Erreur de validation des donnees", erreurs);
    }

    /**
     * Méthode utilitaire privée chargée d'assembler uniformément l'objet ResponseEntity<ErrorResponseDTO>
     * pour l'ensemble des gestionnaires d'exceptions de cette classe.
     *
     * @param status  Le statut HTTP à renvoyer (ex : HttpStatus.NOT_FOUND, HttpStatus.CONFLICT)
     * @param message Le message d'erreur principal destiné au client
     * @param details La map facultative des erreurs détaillées par champ (peut être null)
     * @return L'enveloppe ResponseEntity configurée avec le code statut HTTP et le corps JSON ErrorResponseDTO
     */
    private ResponseEntity<ErrorResponseDTO> buildResponse(HttpStatus status,
                                                           String message,
                                                           Map<String, String> details) {
        // Instanciation du record immuable ErrorResponseDTO avec l'horodatage courant
        ErrorResponseDTO body = new ErrorResponseDTO(
                LocalDateTime.now(),        // Date et heure exactes de l'erreur
                status.value(),             // Code numérique HTTP (ex : 404, 409, 400)
                status.getReasonPhrase(),   // Libellé standard HTTP (ex : "Not Found", "Conflict", "Bad Request")
                message,                    // Message métier explicatif
                details                     // Détails champ par champ (ou null)
        );

        // Encapsule le DTO dans une ResponseEntity avec le code statut HTTP approprié
        return ResponseEntity.status(status).body(body);
    }
}