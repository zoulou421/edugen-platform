package sn.isi.edugen.service_pedagogique.entities;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité JPA représentant une question appartenant à un {@link Quiz} (Figure 9.4, Figure 10)[cite: 5].
 */
@Entity
@Table(name = "question") // Table question (Figure 10)[cite: 5]
public class Question {

    /** Clé primaire auto-incrémentée. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Quiz auquel appartient cette question. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quiz_id", nullable = false) // FK quiz_id (Figure 10)[cite: 5]
    private Quiz quiz;

    /** Énoncé complet de la question. */
    @Column(nullable = false, columnDefinition = "TEXT") // Colonne enonce (Figure 10)[cite: 5]
    private String enonce;

    /** Type de question : QCM, VRAI_FAUX, REPONSE_COURTE[cite: 5]. */
    @Column(nullable = false, length = 30) // Colonne type (Figure 10)[cite: 5]
    private String type;

    /** Ordre d'affichage de la question dans le quiz. */
    @Column(nullable = false) // Colonne ordre (Figure 10)[cite: 5]
    private Integer ordre;

    /** Liste des propositions de réponses associées à cette question. */
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reponse> reponses = new ArrayList<>();

    /** Constructeur par défaut requis par JPA/Hibernate. */
    public Question() {
    }

    // ==================== GETTERS & SETTERS ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Quiz getQuiz() { return quiz; }
    public void setQuiz(Quiz quiz) { this.quiz = quiz; }

    public String getEnonce() { return enonce; }
    public void setEnonce(String enonce) { this.enonce = enonce; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Integer getOrdre() { return ordre; }
    public void setOrdre(Integer ordre) { this.ordre = ordre; }

    public List<Reponse> getReponses() { return reponses; }
    public void setReponses(List<Reponse> reponses) { this.reponses = reponses; }
}