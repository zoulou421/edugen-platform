package sn.isi.edugen.service_utilisateurs.exceptions;

/**
 * Exception métier personnalisée levée lorsqu'une tentative de création ou de mise à jour
 * entre en conflit avec une ressource unique déjà existante en base de données
 * (ex : adresse email déjà utilisée, identifiant Keycloak déjà associé à un autre compte).
 *
 * Rôle architectural :
 * 1. Remplacer les exceptions SQL techniques bas niveau (comme DataIntegrityViolationException)
 *    par une erreur métier explicite et maîtrisée dans la couche Service.
 * 2. Être interceptée de manière centralisée par le GlobalExceptionHandler (@RestControllerAdvice)
 *    afin de retourner un code HTTP 409 (Conflict) accompagné d'un ErrorResponseDTO normalisé.
 * 3. Hériter de RuntimeException (exception non vérifiée / unchecked) afin que Spring
 *    déclenche automatiquement un rollback de la transaction (@Transactional) en cas de conflit,
 *    sans alourdir les signatures des méthodes avec des déclarations "throws".
 */
public class DuplicateResourceException extends RuntimeException {

    /**
     * Constructeur permettant d'initialiser l'exception avec un message descriptif
     * destiné à être renvoyé dans le corps JSON de la réponse d'erreur HTTP 409.
     *
     * Exemple d'utilisation dans UtilisateurService :
     * if (utilisateurRepository.existsByEmail(dto.email())) {
     *     throw new DuplicateResourceException("Un utilisateur existe déjà avec l'email : " + dto.email());
     * }
     *
     * @param message Message explicite détaillant la nature du doublon détecté
     */
    public DuplicateResourceException(String message) {
        // Transmet le message d'erreur à la classe mère RuntimeException
        // afin qu'il soit accessible via la méthode standard exception.getMessage()
        super(message);
    }
}