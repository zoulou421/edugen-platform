package sn.isi.edugen.service_pedagogique.entities;

import jakarta.persistence.*;

/**
 * Entité JPA conservant la réponse exacte d'un apprenant à une question donnée
 * dans le cadre d'un {@link Resultat}, permettant la correction automatique (F12)[cite: 5].
 */
@Entity
@Table(name = "reponse_apprenant") // Table reponse_apprenant (Figure 10)[cite: 5]
public class ReponseApprenant {

    /** Clé primaire auto-incrémentée. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Résultat global auquel se rattache cette réponse. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resultat_id", nullable = false) // FK resultat_id (Figure 10)[cite: 5]
    private Resultat resultat;

    /** Question à laquelle l'apprenant a répondu. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false) // FK question_id (Figure 10)[cite: 5]
    private Question question;

    /** Réponse sélectionnée (nullable dans le cas d'une réponse libre). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reponse_id") // FK reponse_id nullable (Figure 10)[cite: 5]
    private Reponse reponseSelectionnee;

    /** Texte libre saisi par l'apprenant (pour les questions ouvertes). */
    @Column(name = "reponse_libre", columnDefinition = "TEXT") // Colonne reponse_libre (Figure 10)[cite: 5]
    private String reponseLibre;

    /** Indique si la réponse a été évaluée comme correcte. */
    @Column(name = "est_correcte", nullable = false) // Colonne est_correcte (Figure 10)[cite: 5]
    private Boolean estCorrecte = false;

    /** Nombre de points obtenus pour cette question. */
    @Column(name = "points_obtenus", nullable = false) // Colonne points_obtenus (Figure 10)[cite: 5]
    private Float pointsObtenus = 0.0f;

    /** Constructeur par défaut requis par JPA/Hibernate. */
    public ReponseApprenant() {
    }

    // ==================== GETTERS & SETTERS ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Resultat getResultat() { return resultat; }
    public void setResultat(Resultat resultat) { this.resultat = resultat; }

    public Question getQuestion() { return question; }
    public void setQuestion(Question question) { this.question = question; }

    public Reponse getReponseSelectionnee() { return reponseSelectionnee; }
    public void setReponseSelectionnee(Reponse reponseSelectionnee) { this.reponseSelectionnee = reponseSelectionnee; }

    public String getReponseLibre() { return reponseLibre; }
    public void setReponseLibre(String reponseLibre) { this.reponseLibre = reponseLibre; }

    public Boolean getEstCorrecte() { return estCorrecte; }
    public void setEstCorrecte(Boolean estCorrecte) { this.estCorrecte = estCorrecte; }

    public Float getPointsObtenus() { return pointsObtenus; }
    public void setPointsObtenus(Float pointsObtenus) { this.pointsObtenus = pointsObtenus; }
}