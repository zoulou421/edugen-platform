package sn.isi.edugen.service_pedagogique.exceptions;

/**
 * Exception levée lorsqu'une ressource demandée (ressource pédagogique, cours, quiz,
 * question, réponse, validation ou résultat) est introuvable en base de données.
 * Traduite en réponse HTTP {@code 404 Not Found} par {@link GlobalExceptionHandler}.
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Construit l'exception avec un message explicatif.
     *
     * @param message description de la ressource introuvable
     */
    public ResourceNotFoundException(String message) {
        super(message); // Transmet le message à la classe mère RuntimeException
    }
}