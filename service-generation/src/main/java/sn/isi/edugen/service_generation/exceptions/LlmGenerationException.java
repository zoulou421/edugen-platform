package sn.isi.edugen.service_generation.exceptions;

/**
 * Exception métier levée lorsqu'une erreur survient pendant l'appel au modèle de langage (LLM / Ollama)
 * ou lorsque la réponse produite reste non conforme au schéma JSON attendu après toutes les tentatives.
 *
 * <p>Correspondance avec la conception du mémoire :
 * <ul>
 *     <li><b>Pipeline RAG (Figure 10.1, étapes 11 et 12) :</b> La réponse du LLM est vérifiée
 *     contre le schéma JSON attendu (section 3.2.2.5). Si elle est invalide, la génération est
 *     relancée jusqu'à {@code nb_tentatives} fois (Tableau 27.1).</li>
 *     <li><b>Contrainte CQ3 &amp; F13 :</b> En cas d'échec final après relances, une erreur
 *     explicite est signalée à l'utilisateur et journalisée dans le sujet Kafka
 *     {@code evenements.audit}.</li>
 * </ul>
 * </p>
 */
public class LlmGenerationException extends RuntimeException {

    /**
     * Construit une nouvelle exception avec un message explicatif.
     *
     * @param message description claire de l'échec de génération ou de validation JSON
     */
    public LlmGenerationException(String message) {
        super(message);
    }

    /**
     * Construit une nouvelle exception avec un message explicatif et la cause technique d'origine.
     *
     * @param message description claire de l'échec de génération
     * @param cause   exception technique sous-jacente (ex. erreur réseau Ollama, erreur de parsing JSON)
     */
    public LlmGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}