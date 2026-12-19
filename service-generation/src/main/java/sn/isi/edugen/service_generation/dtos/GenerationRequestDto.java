package sn.isi.edugen.service_generation.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO représentant une demande de génération envoyée par un apprenant
 * (ou relayée depuis la passerelle API / le frontend Angular).
 *
 * <p>Couvre deux fonctionnalités du mémoire :
 * <ul>
 *     <li><b>F7 :</b> Poser une question en langage naturel pour obtenir une réponse contextualisée.</li>
 *     <li><b>F8 :</b> Demander la génération automatique d'un cours personnalisé.</li>
 * </ul>
 * </p>
 */
public class GenerationRequestDto {

    /**
     * Identifiant de l'apprenant à l'origine de la demande.
     * Utilisé par {@code service-rag} pour restreindre la recherche aux matières autorisées (F16 / CQ4).
     */
    @NotNull(message = "L'identifiant de l'utilisateur est obligatoire.")
    private Integer utilisateurId;

    /**
     * Identifiant de la matière concernée par la demande.
     * Obligatoire pour un cours (F8) ; facultatif pour une question générale (F7, cf. Figure 9.5).
     */
    private Integer matiereId;

    /**
     * Question ou consigne formulée en langage naturel par l'apprenant (F6).
     */
    @NotBlank(message = "La consigne ou question ne peut pas être vide.")
    private String consigne;

    /**
     * Niveau académique visé (ex. "Licence 2", "Master 1"), utilisé pour personnaliser un cours (F8).
     */
    private String niveau;

    /**
     * Constructeur par défaut requis par Jackson.
     */
    public GenerationRequestDto() {
    }

    // =========================================================================
    // GETTERS ET SETTERS
    // =========================================================================

    public Integer getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(Integer utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    public Integer getMatiereId() {
        return matiereId;
    }

    public void setMatiereId(Integer matiereId) {
        this.matiereId = matiereId;
    }

    public String getConsigne() {
        return consigne;
    }

    public void setConsigne(String consigne) {
        this.consigne = consigne;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }
}