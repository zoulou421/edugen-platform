package sn.isi.edugen.service_pedagogique.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO représentant un quiz ou une évaluation générée automatiquement (F9, F12)[cite: 1].
 * Correspond à l'entité {@code Quiz} qui hérite de {@code ContenuGenere} (Figure 9.3, Figure 10)[cite: 1].
 */
public class QuizDTO {

    /** Identifiant unique du quiz (partagé avec {@code contenu_genere.id}). */
    private Long id;

    /** Identifiant de la matière rattachée (obligatoire). */
    @NotNull(message = "L'identifiant de la matière est obligatoire.")
    private Long matiereId;

    /** Identifiant de l'utilisateur ayant demandé la génération. */
    @NotNull(message = "L'identifiant de l'utilisateur est obligatoire.")
    private Long utilisateurId;

    /** Titre du quiz ou de l'évaluation (obligatoire). */
    @NotBlank(message = "Le titre du quiz est obligatoire.")
    private String titre;

    /** Consigne initiale formulée par l'apprenant (F6)[cite: 1]. */
    private String consigne;

    /** Type d'évaluation : {@code QUIZ} ou {@code EVALUATION} (Figure 9.3)[cite: 1]. */
    @NotBlank(message = "Le type est obligatoire.")
    @Pattern(regexp = "QUIZ|EVALUATION", message = "Le type doit être QUIZ ou EVALUATION.")
    private String type;

    /** Durée conseillée ou maximale en minutes. */
    @NotNull(message = "La durée est obligatoire.")
    private Integer duree;

    /** Note maximale possible (ex: 20.0). */
    @NotNull(message = "La note maximale est obligatoire.")
    private Float noteMax;

    /** Statut dans le cycle de vie : GENERE, VALIDE, REJETE ou PUBLIE[cite: 1]. */
    private String statut;

    /** Date et heure de génération du quiz. */
    private LocalDateTime dateGeneration;

    /** Date de publication officielle par l'administrateur (F17)[cite: 1]. */
    private LocalDate datePublication;

    /** Liste des questions composant ce quiz (avec leurs options de réponses). */
    @Valid // Valide chaque QuestionDTO de la liste
    private List<QuestionDTO> questions = new ArrayList<>();

    /** Constructeur par défaut requis par Jackson. */
    public QuizDTO() {
    }

    // ==================== GETTERS & SETTERS ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getMatiereId() { return matiereId; }
    public void setMatiereId(Long matiereId) { this.matiereId = matiereId; }

    public Long getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(Long utilisateurId) { this.utilisateurId = utilisateurId; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getConsigne() { return consigne; }
    public void setConsigne(String consigne) { this.consigne = consigne; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Integer getDuree() { return duree; }
    public void setDuree(Integer duree) { this.duree = duree; }

    public Float getNoteMax() { return noteMax; }
    public void setNoteMax(Float noteMax) { this.noteMax = noteMax; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public LocalDateTime getDateGeneration() { return dateGeneration; }
    public void setDateGeneration(LocalDateTime dateGeneration) { this.dateGeneration = dateGeneration; }

    public LocalDate getDatePublication() { return datePublication; }
    public void setDatePublication(LocalDate datePublication) { this.datePublication = datePublication; }

    public List<QuestionDTO> getQuestions() { return questions; }
    public void setQuestions(List<QuestionDTO> questions) { this.questions = questions; }
}