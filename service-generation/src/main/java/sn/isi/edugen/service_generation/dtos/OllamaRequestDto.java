package sn.isi.edugen.service_generation.dtos;

/**
 * DTO représentant le corps de la requête HTTP POST envoyée au serveur LLM local (Ollama,
 * endpoint {@code /api/generate}).
 *
 * <p>Permet d'appliquer dynamiquement le modèle {@code modeleLlm} configuré par
 * l'administrateur dans {@code configuration_moteur_ia} (F15) et d'imposer une sortie JSON
 * stricte (CQ3).</p>
 */
public class OllamaRequestDto {

    /**
     * Nom du modèle de langage (LLM) à solliciter (ex. "llama3.2", "mistral").
     */
    private String model;

    /**
     * Prompt complet construit selon les 4 blocs décrits dans la section 3.2.2.5 :
     * consignes générales, extraits numérotés, demande de l'apprenant et schéma JSON attendu.
     */
    private String prompt;

    /**
     * Format de sortie exigé (ex. {@code "json"} pour forcer le LLM à ne retourner que du JSON).
     */
    private String format;

    /**
     * Désactive le streaming (mis à {@code false}) afin de recevoir la réponse JSON complète
     * en une seule fois pour pouvoir la valider immédiatement (CQ3).
     */
    private boolean stream;

    /**
     * Constructeur par défaut requis par Jackson.
     */
    public OllamaRequestDto() {
    }

    /**
     * Constructeur complet pratique pour créer rapidement une requête vers Ollama.
     *
     * @param model  le modèle LLM configuré (F15)
     * @param prompt le prompt RAG à 4 blocs
     * @param format le format de sortie attendu (ex. "json")
     * @param stream {@code false} pour recevoir la réponse complète d'un seul bloc
     */
    public OllamaRequestDto(String model, String prompt, String format, boolean stream) {
        this.model = model;
        this.prompt = prompt;
        this.format = format;
        this.stream = stream;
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

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public boolean isStream() {
        return stream;
    }

    public void setStream(boolean stream) {
        this.stream = stream;
    }
}