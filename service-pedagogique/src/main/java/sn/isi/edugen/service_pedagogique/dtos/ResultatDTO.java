package sn.isi.edugen.service_pedagogique.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO représentant le résultat global obtenu par un apprenant lors d'une tentative sur un quiz (F12)[cite: 1].
 * Correspond à l'entité {@code Resultat} (Figure 9.4, Figure 10)[cite: 1].
 */
public class ResultatDTO {

    /** Identifiant unique du résultat (null lors de l'enregistrement). */
    private Long id;

    /** Identifiant de l'apprenant (FK logique vers service-utilisateurs). */
    @NotNull(message = "L'identifiant de l'apprenant est obligatoire.")
    private Long utilisateurId;

    /** Identifiant du quiz réalisé (obligatoire). */
    @NotNull(message = "L'identifiant du quiz est obligatoire.")
    private Long quizId;

    /** Titre du quiz (pratique pour l'affichage côté frontend Angular). */
    private String quizTitre;

    /** Score total obtenu par l'apprenant. */
    @NotNull(message = "Le score est obligatoire.")
    private Float score;

    /** Date et heure de réalisation du quiz. */
    private LocalDateTime dateRealisation;

    /** Numéro de la tentative (1, 2, 3...). */
    private Integer tentative;

    /** Détail des réponses soumises par l'apprenant pour chaque question. */
    @Valid // Valide chaque ReponseApprenantDTO de la liste
    private List<ReponseApprenantDTO> reponsesApprenant = new ArrayList<>();

    /** Constructeur par défaut requis par Jackson. */
    public ResultatDTO() {
    }

    // ==================== GETTERS & SETTERS ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(Long utilisateurId) { this.utilisateurId = utilisateurId; }

    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }

    public String getQuizTitre() { return quizTitre; }
    public void setQuizTitre(String quizTitre) { this.quizTitre = quizTitre; }

    public Float getScore() { return score; }
    public void setScore(Float score) { this.score = score; }

    public LocalDateTime getDateRealisation() { return dateRealisation; }
    public void setDateRealisation(LocalDateTime dateRealisation) { this.dateRealisation = dateRealisation; }

    public Integer getTentative() { return tentative; }
    public void setTentative(Integer tentative) { this.tentative = tentative; }

    public List<ReponseApprenantDTO> getReponsesApprenant() { return reponsesApprenant; }
    public void setReponsesApprenant(List<ReponseApprenantDTO> reponsesApprenant) { this.reponsesApprenant = reponsesApprenant; }
}