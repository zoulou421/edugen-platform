package sn.isi.edugen.service_pedagogique.entities;

import jakarta.persistence.*;

/**
 * Entité JPA représentant une option de réponse proposée pour une {@link Question} (Figure 9.4, Figure 10)[cite: 5].
 */
@Entity
@Table(name = "reponse") // Table reponse (Figure 10)[cite: 5]
public class Reponse {

    /** Clé primaire auto-incrémentée. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Question à laquelle cette option de réponse est rattachée. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false) // FK question_id (Figure 10)[cite: 5]
    private Question question;

    /** Libellé affiché de l'option de réponse. */
    @Column(nullable = false, length = 500) // Colonne texte (Figure 10)[cite: 5]
    private String texte;

    /** Indique si cette option est la bonne réponse (permet la correction automatique F12)[cite: 5]. */
    @Column(name = "est_correcte", nullable = false) // Colonne est_correcte (Figure 10)[cite: 5]
    private Boolean estCorrecte = false;

    /** Constructeur par défaut requis par JPA/Hibernate. */
    public Reponse() {
    }

    // ==================== GETTERS & SETTERS ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Question getQuestion() { return question; }
    public void setQuestion(Question question) { this.question = question; }

    public String getTexte() { return texte; }
    public void setTexte(String texte) { this.texte = texte; }

    public Boolean getEstCorrecte() { return estCorrecte; }
    public void setEstCorrecte(Boolean estCorrecte) { this.estCorrecte = estCorrecte; }
}