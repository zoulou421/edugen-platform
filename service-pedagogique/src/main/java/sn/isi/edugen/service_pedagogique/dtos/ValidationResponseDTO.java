package sn.isi.edugen.service_pedagogique.dtos;

import java.time.LocalDateTime;

/**
 * DTO renvoyé par l'API REST pour représenter une décision de validation pédagogique enregistrée[cite: 1].
 */
public class ValidationResponseDTO {

    /** Identifiant unique de la validation. */
    private Long id;

    /** Identifiant du contenu généré concerné. */
    private Long contenuId;

    /** Titre du contenu généré (pratique pour l'affichage côté frontend). */
    private String contenuTitre;

    /** Identifiant de l'enseignant validateur. */
    private Long utilisateurId;

    /** Décision enregistrée : VALIDE ou REJETE[cite: 1]. */
    private String decision;

    /** Commentaire de l'enseignant. */
    private String commentaire;

    /** Date et heure exactes de la validation. */
    private LocalDateTime dateValidation;

    /** Constructeur par défaut. */
    public ValidationResponseDTO() {
    }

    // ==================== GETTERS & SETTERS ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getContenuId() { return contenuId; }
    public void setContenuId(Long contenuId) { this.contenuId = contenuId; }

    public String getContenuTitre() { return contenuTitre; }
    public void setContenuTitre(String contenuTitre) { this.contenuTitre = contenuTitre; }

    public Long getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(Long utilisateurId) { this.utilisateurId = utilisateurId; }

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }

    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }

    public LocalDateTime getDateValidation() { return dateValidation; }
    public void setDateValidation(LocalDateTime dateValidation) { this.dateValidation = dateValidation; }
}