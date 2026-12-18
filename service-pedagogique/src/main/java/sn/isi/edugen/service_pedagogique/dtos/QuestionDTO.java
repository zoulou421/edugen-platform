package sn.isi.edugen.service_pedagogique.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO représentant une question appartenant à un quiz[cite: 1].
 * Correspond à l'entité {@code Question} (Figure 9.4, Figure 10)[cite: 1].
 */
public class QuestionDTO {

    /** Identifiant unique de la question (null lors de la création). */
    private Long id;

    /** Identifiant du quiz auquel appartient cette question. */
    private Long quizId;

    /** Énoncé complet de la question (obligatoire). */
    @NotBlank(message = "L'énoncé de la question est obligatoire.")
    private String enonce;

    /** Type de question : QCM, VRAI_FAUX ou REPONSE_COURTE[cite: 1]. */
    @NotBlank(message = "Le type de question est obligatoire.")
    @Size(max = 30, message = "Le type de question ne peut pas dépasser 30 caractères.")
    private String type;

    /** Ordre d'affichage de la question dans le quiz (1, 2, 3...). */
    @NotNull(message = "L'ordre de la question est obligatoire.")
    private Integer ordre;

    /** Liste des propositions de réponses associées (validées récursivement avec @Valid). */
    @Valid // Déclenche la validation Bean Validation sur chaque ReponseDTO de la liste
    private List<ReponseDTO> reponses = new ArrayList<>();

    /** Constructeur par défaut requis par Jackson. */
    public QuestionDTO() {
    }

    // ==================== GETTERS & SETTERS ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }

    public String getEnonce() { return enonce; }
    public void setEnonce(String enonce) { this.enonce = enonce; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Integer getOrdre() { return ordre; }
    public void setOrdre(Integer ordre) { this.ordre = ordre; }

    public List<ReponseDTO> getReponses() { return reponses; }
    public void setReponses(List<ReponseDTO> reponses) { this.reponses = reponses; }
}