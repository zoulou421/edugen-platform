package sn.isi.edugen.service_utilisateurs.exceptions;

/**
 * Exception métier personnalisée levée lorsqu'une ressource demandée par le client
 * (utilisateur, rôle ou matière) est introuvable dans la base de données PostgreSQL.
 *
 * Rôle architectural :
 * 1. Remplacer les retours "null" ou les exceptions techniques génériques (comme NoSuchElementException)
 *    par une exception métier explicite lors de l'utilisation des Optional retournés par Spring Data JPA.
 * 2. Être interceptée de manière centralisée par le GlobalExceptionHandler (@RestControllerAdvice)
 *    afin de retourner automatiquement un code HTTP 404 (Not Found) encapsulé dans un ErrorResponseDTO.
 * 3. Hériter de RuntimeException (exception non vérifiée / unchecked) pour permettre le déclenchement
 *    automatique d'un rollback Spring en cas d'échec au milieu d'une transaction (@Transactional),
 *    tout en gardant des signatures de méthodes épurées (sans clause "throws").
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Constructeur initialisant l'exception avec un message descriptif précis
     * indiquant quelle ressource et quel identifiant n'ont pas été trouvés.
     *
     * Exemple d'utilisation courante dans UtilisateurService :
     * Utilisateur utilisateur = utilisateurRepository.findById(id)
     *         .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec l'ID : " + id));
     *
     * @param message Message explicatif destiné à être inclus dans le JSON d'erreur HTTP 404
     */
    public ResourceNotFoundException(String message) {
        // Transmet le message d'erreur à la super-classe RuntimeException
        // pour qu'il soit récupéré par GlobalExceptionHandler via ex.getMessage()
        super(message);
    }
}