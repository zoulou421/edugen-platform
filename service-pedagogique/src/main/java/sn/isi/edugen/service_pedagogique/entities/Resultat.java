package sn.isi.edugen.service_pedagogique.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité JPA enregistrant le résultat global d'un apprenant lors d'une tentative sur un {@link Quiz}
 * (Fonctionnalité F12, Figure 9.4, Figure 10)[cite: 5].
 */
@Entity
@Table(name = "resultat") // Table resultat (Figure 10)[cite: 5]
public class Resultat {

    /** Clé primaire auto-incrémentée. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Identifiant de l'apprenant ayant passé le quiz (FK logique vers service-utilisateurs). */
    @Column(name = "utilisateur_id", nullable = false) // Colonne utilisateur_id (Figure 10)[cite: 5]
    private Long utilisateurId;

    /** Quiz concerné par ce résultat. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quiz_id", nullable = false) // FK quiz_id (Figure 10)[cite: 5]
    private Quiz quiz;

    /** Score total obtenu par l'apprenant après correction automatique. */
    @Column(nullable = false) // Colonne score (Figure 10)[cite: 5]
    private Float score;

    /** Date et heure de réalisation du quiz. */
    @Column(name = "date_realisation", nullable = false) // Colonne date_realisation (Figure 10)[cite: 5]
    private LocalDateTime dateRealisation = LocalDateTime.now();

    /** Numéro de la tentative de l'apprenant pour ce quiz (1, 2, 3...). */
    @Column(nullable = false) // Colonne tentative (Figure 10)[cite: 5]
    private Integer tentative = 1;

    /** Détail des réponses soumises par l'apprenant question par question. */
    @OneToMany(mappedBy = "resultat", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReponseApprenant> reponsesApprenant = new ArrayList<>();

    /** Constructeur par défaut requis par JPA/Hibernate. */
    public Resultat() {
    }

    // ==================== GETTERS & SETTERS ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(Long utilisateurId) { this.utilisateurId = utilisateurId; }

    public Quiz getQuiz() { return quiz; }
    public void setQuiz(Quiz quiz) { this.quiz = quiz; }

    public Float getScore() { return score; }
    public void setScore(Float score) { this.score = score; }

    public LocalDateTime getDateRealisation() { return dateRealisation; }
    public void setDateRealisation(LocalDateTime dateRealisation) { this.dateRealisation = dateRealisation; }

    public Integer getTentative() { return tentative; }
    public void setTentative(Integer tentative) { this.tentative = tentative; }

    public List<ReponseApprenant> getReponsesApprenant() { return reponsesApprenant; }
    public void setReponsesApprenant(List<ReponseApprenant> reponsesApprenant) { this.reponsesApprenant = reponsesApprenant; }
}