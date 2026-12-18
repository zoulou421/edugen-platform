package sn.isi.edugen.service_pedagogique.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO représentant une proposition de réponse pour une question de quiz[cite: 1].
 * Correspond à l'entité {@code Reponse} (Figure 9.4, Figure 10)[cite: 1].
 */
public class ReponseDTO {

    /** Identifiant unique de la réponse (null lors de la création). */
    private Long id;

    /** Identifiant de la question associée (utilisé lors d'une création unitaire). */
    private Long questionId;

    /** Libellé affiché de l'option de réponse (obligatoire). */
    @NotBlank(message = "Le texte de la réponse est obligatoire.")
    @Size(max = 500, message = "Le texte de la réponse ne peut pas dépasser 500 caractères.")
    private String texte;

    /** Indique si cette option est la bonne réponse (permet la correction automatique F12)[cite: 1]. */
    @NotNull(message = "L'indicateur estCorrecte est obligatoire.")
    private Boolean estCorrecte;

    /** Constructeur par défaut requis par Jackson. */
    public ReponseDTO() {
    }

    // ==================== GETTERS & SETTERS ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public String getTexte() { return texte; }
    public void setTexte(String texte) { this.texte = texte; }

    public Boolean getEstCorrecte() { return estCorrecte; }
    public void setEstCorrecte(Boolean estCorrecte) { this.estCorrecte = estCorrecte; }
}