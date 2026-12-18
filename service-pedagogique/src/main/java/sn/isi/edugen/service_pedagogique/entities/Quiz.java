package sn.isi.edugen.service_pedagogique.entities;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité JPA représentant un quiz ou une évaluation générée automatiquement (F9, F12).
 * <p>
 * Hérite de {@link ContenuGenere} : sa table {@code quiz} partage son {@code id}
 * avec {@code contenu_genere} (Tableau 26, Figure 10)[cite: 5].
 * </p>
 */
@Entity // Entité JPA fille
@Table(name = "quiz") // Nom de la table dans PostgreSQL (Figure 10)[cite: 5]
@PrimaryKeyJoinColumn(name = "id") // Partage la PK/FK id avec contenu_genere[cite: 5]
public class Quiz extends ContenuGenere {

    /** Type d'évaluation : {@code QUIZ} ou {@code EVALUATION} (Figure 9.3)[cite: 5]. */
    @Column(nullable = false, length = 30) // Colonne type (Figure 10)[cite: 5]
    private String type;

    /** Durée conseillée ou maximale en minutes pour réaliser le quiz. */
    @Column(nullable = false) // Colonne duree (Figure 10)[cite: 5]
    private Integer duree;

    /** Note maximale possible (ex: 20.0). */
    @Column(name = "note_max", nullable = false) // Colonne note_max (Figure 10)[cite: 5]
    private Float noteMax;

    /**
     * Liste des questions composant ce quiz (relation de composition).
     * {@code CascadeType.ALL} propage les sauvegardes/suppressions aux questions.
     */
    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Question> questions = new ArrayList<>();

    /** Constructeur par défaut requis par JPA/Hibernate. */
    public Quiz() {
        super(); // Initialise la partie ContenuGenere
    }

    // ==================== GETTERS & SETTERS ====================

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Integer getDuree() { return duree; }
    public void setDuree(Integer duree) { this.duree = duree; }

    public Float getNoteMax() { return noteMax; }
    public void setNoteMax(Float noteMax) { this.noteMax = noteMax; }

    public List<Question> getQuestions() { return questions; }
    public void setQuestions(List<Question> questions) { this.questions = questions; }
}