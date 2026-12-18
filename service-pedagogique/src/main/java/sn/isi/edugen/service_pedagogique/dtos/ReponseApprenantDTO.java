package sn.isi.edugen.service_pedagogique.dtos;

import jakarta.validation.constraints.NotNull;

/**
 * DTO représentant la réponse donnée par un apprenant à une question lors d'un quiz (F12)[cite: 1].
 * Correspond à l'entité {@code ReponseApprenant} (Figure 9.4, Figure 10)[cite: 1].
 */
public class ReponseApprenantDTO {

    /** Identifiant unique de la réponse de l'apprenant (null lors de la soumission). */
    private Long id;

    /** Identifiant du résultat global auquel se rattache cette réponse. */
    private Long resultatId;

    /** Identifiant de la question concernée (obligatoire). */
    @NotNull(message = "L'identifiant de la question est obligatoire.")
    private Long questionId;

    /** Identifiant de l'option sélectionnée (nullable dans le cas d'une réponse libre). */
    private Long reponseId;

    /** Texte libre saisi par l'apprenant (pour les questions ouvertes). */
    private String reponseLibre;

    /** Indique si la réponse a été évaluée comme correcte (renseigné après correction F12)[cite: 1]. */
    private Boolean estCorrecte;

    /** Nombre de points obtenus pour cette question. */
    private Float pointsObtenus;

    /** Constructeur par défaut requis par Jackson. */
    public ReponseApprenantDTO() {
    }

    // ==================== GETTERS & SETTERS ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getResultatId() { return resultatId; }
    public void setResultatId(Long resultatId) { this.resultatId = resultatId; }

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public Long getReponseId() { return reponseId; }
    public void setReponseId(Long reponseId) { this.reponseId = reponseId; }

    public String getReponseLibre() { return reponseLibre; }
    public void setReponseLibre(String reponseLibre) { this.reponseLibre = reponseLibre; }

    public Boolean getEstCorrecte() { return estCorrecte; }
    public void setEstCorrecte(Boolean estCorrecte) { this.estCorrecte = estCorrecte; }

    public Float getPointsObtenus() { return pointsObtenus; }
    public void setPointsObtenus(Float pointsObtenus) { this.pointsObtenus = pointsObtenus; }
}