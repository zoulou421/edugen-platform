package sn.isi.edugen.service_generation.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * DTO représentant la réponse structurée en JSON retournée par {@code service-generation}
 * conformément à la contrainte de qualité <b>CQ3</b> et à la <b>section 3.2.2.5</b> du mémoire.
 *
 * <p>Trois cas de figure sont couverts par ce schéma :
 * <ol>
 *     <li><b>Cours généré (F8) :</b>
 *     {@code {"statut":"ok", "titre":"...", "niveau":"...", "contenu":"...", "sources":[1,3,4]}}</li>
 *     <li><b>Réponse à une question (F7) :</b>
 *     {@code {"statut":"ok", "reponse":"...", "sources":[2,5]}}</li>
 *     <li><b>Insuffisance documentaire (CQ3 / CQ4) :</b>
 *     {@code {"statut":"insuffisant", "message":"Les extraits fournis ne traitent pas..."}}</li>
 * </ol>
 * </p>
 *
 * <p>L'annotation {@link JsonInclude} avec {@code NON_NULL} garantit que les champs non pertinents
 * pour le cas courant ne sont pas sérialisés dans le JSON final.</p>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GenerationResponseDto {

    /**
     * Statut de la génération : {@code "ok"} si le contenu a été produit à partir des sources,
     * ou {@code "insuffisant"} si le corpus documentaire ne permet pas de répondre.
     */
    private String statut;

    /**
     * Titre du cours généré (renseigné uniquement pour F8 lorsque {@code statut = "ok"}).
     */
    private String titre;

    /**
     * Niveau académique du cours généré (renseigné uniquement pour F8 lorsque {@code statut = "ok"}).
     */
    private String niveau;

    /**
     * Texte structuré du cours généré (renseigné uniquement pour F8 lorsque {@code statut = "ok"}).
     */
    private String contenu;

    /**
     * Texte de la réponse générée à une question en langage naturel
     * (renseigné uniquement pour F7 lorsque {@code statut = "ok"}).
     */
    private String reponse;

    /**
     * Liste des numéros d'extraits du prompt (ou identifiants de fragments après conversion)
     * sur lesquels s'appuie le contenu généré (traçabilité CQ4).
     */
    private List<Integer> sources;

    /**
     * Message explicatif renseigné uniquement lorsque {@code statut = "insuffisant"}.
     */
    private String message;

    /**
     * Constructeur par défaut requis par Jackson.
     */
    public GenerationResponseDto() {
    }

    /**
     * Méthode utilitaire (factory) pour construire rapidement une réponse d'insuffisance documentaire.
     *
     * @param message explication de ce qui manque dans le corpus pédagogique
     * @return un DTO avec {@code statut = "insuffisant"}
     */
    public static GenerationResponseDto insuffisant(String message) {
        GenerationResponseDto dto = new GenerationResponseDto();
        dto.setStatut("insuffisant");
        dto.setMessage(message);
        return dto;
    }

    // =========================================================================
    // GETTERS ET SETTERS
    // =========================================================================

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public String getReponse() {
        return reponse;
    }

    public void setReponse(String reponse) {
        this.reponse = reponse;
    }

    public List<Integer> getSources() {
        return sources;
    }

    public void setSources(List<Integer> sources) {
        this.sources = sources;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}