package sn.isi.edugen.service_pedagogique.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entité JPA traçant une décision de validation ou de rejet prise par un enseignant
 * sur un {@link ContenuGenere} (Fonctionnalité F10)[cite: 5].
 */
@Entity // Entité JPA
@Table(name = "validation") // Nom exact de la table (Figure 10)[cite: 5]
public class Validation {

    /** Clé primaire auto-incrémentée. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Contenu généré concerné par cette validation (relation N-1). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false) // Chargement paresseux pour éviter les requêtes inutiles
    @JoinColumn(name = "contenu_id", nullable = false) // FK contenu_id (Figure 10)[cite: 5]
    private ContenuGenere contenuGenere;

    /** Identifiant de l'enseignant validateur (FK logique vers service-utilisateurs). */
    @Column(name = "utilisateur_id", nullable = false) // Colonne utilisateur_id (Figure 10)[cite: 5]
    private Long utilisateurId;

    /** Décision prise par l'enseignant : {@code VALIDE} ou {@code REJETE}[cite: 5]. */
    @Column(nullable = false, length = 30) // Colonne decision (Figure 10)[cite: 5]
    private String decision;

    /** Commentaire pédagogique ou justification du rejet. */
    @Column(columnDefinition = "TEXT") // Colonne commentaire (Figure 10)[cite: 5]
    private String commentaire;

    /** Date et heure de la validation. */
    @Column(name = "date_validation", nullable = false) // Colonne date_validation (Figure 10)[cite: 5]
    private LocalDateTime dateValidation = LocalDateTime.now();

    /** Constructeur par défaut requis par JPA/Hibernate. */
    public Validation() {
    }

    // ==================== GETTERS & SETTERS ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ContenuGenere getContenuGenere() { return contenuGenere; }
    public void setContenuGenere(ContenuGenere contenuGenere) { this.contenuGenere = contenuGenere; }

    public Long getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(Long utilisateurId) { this.utilisateurId = utilisateurId; }

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }

    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }

    public LocalDateTime getDateValidation() { return dateValidation; }
    public void setDateValidation(LocalDateTime dateValidation) { this.dateValidation = dateValidation; }
}