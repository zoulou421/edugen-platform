package sn.isi.edugen.service_generation.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * DTO représentant la réponse JSON brute retournée par l'endpoint {@code /api/generate} d'Ollama.
 *
 * <p>L'annotation {@link JsonIgnoreProperties} avec {@code ignoreUnknown = true} évite toute
 * erreur de désérialisation si Ollama retourne des métadonnées techniques supplémentaires
 * (durée d'inférence, nombre de tokens, etc.).</p>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class OllamaResponseDto {

    /**
     * Nom du modèle qui a généré la réponse.
     */
    private String model;

    /**
     * Contenu textuel généré par le LLM (doit être une chaîne JSON conforme au schéma CQ3,
     * qui sera ensuite parsée et validée dans la couche {@code services}).
     */
    private String response;

    /**
     * Indique si la génération est terminée ({@code true} lorsque {@code stream = false}).
     */
    private boolean done;

    /**
     * Constructeur par défaut requis par Jackson.
     */
    public OllamaResponseDto() {
    }

    // =========================================================================
    // GETTERS ET SETTERS
    // =========================================================================

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }
}