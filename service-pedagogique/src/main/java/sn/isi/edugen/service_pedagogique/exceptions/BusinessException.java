package sn.isi.edugen.service_pedagogique.exceptions;

/**
 * Exception levée lorsqu'une règle métier de la plateforme EduGen n'est pas respectée
 * (ex: publication d'un contenu non validé, transition de statut invalide, réponse
 * n'appartenant pas à la question indiquée).
 * Traduite en réponse HTTP {@code 400 Bad Request} par {@link GlobalExceptionHandler}.
 */
public class BusinessException extends RuntimeException {

    /**
     * Construit l'exception avec le détail de la règle métier violée.
     *
     * @param message message d'erreur métier
     */
    public BusinessException(String message) {
        super(message); // Transmet le message à RuntimeException
    }
}