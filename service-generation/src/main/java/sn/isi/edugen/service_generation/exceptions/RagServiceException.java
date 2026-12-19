package sn.isi.edugen.service_generation.exceptions;

/**
 * Exception métier levée lorsqu'une erreur survient pendant la communication avec
 * le microservice de recherche documentaire {@code service-rag} (Python / pgvector).
 *
 * <p>Correspondance avec la conception du mémoire :
 * <ul>
 *     <li><b>Phase 2 du pipeline RAG (Figure 10.1, étapes 7 à 9) :</b> {@code service-generation}
 *     interroge {@code service-rag} pour récupérer les fragments pertinents correspondant
 *     à la requête de l'apprenant (F5, F6).</li>
 *     <li><b>Contrainte CQ3 :</b> Le système doit gérer proprement les erreurs et ne pas
 *     produire de réponse non étayée si la recherche documentaire échoue.</li>
 * </ul>
 * </p>
 *
 * <p>Hérite de {@link RuntimeException} afin d'être interceptée automatiquement par
 * {@link GlobalExceptionHandler} sans alourdir la signature des méthodes métier.</p>
 */
public class RagServiceException extends RuntimeException {

    /**
     * Construit une nouvelle exception avec un message explicatif.
     *
     * @param message description claire de l'erreur survenue avec {@code service-rag}
     */
    public RagServiceException(String message) {
        super(message);
    }

    /**
     * Construit une nouvelle exception avec un message explicatif et la cause technique d'origine.
     *
     * @param message description claire de l'erreur survenue avec {@code service-rag}
     * @param cause   exception technique sous-jacente (ex. timeout HTTP, connexion refusée)
     */
    public RagServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}