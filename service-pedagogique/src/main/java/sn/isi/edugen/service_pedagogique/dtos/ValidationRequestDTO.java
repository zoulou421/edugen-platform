package sn.isi.edugen.service_pedagogique.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * DTO utilisé par un enseignant pour valider ou rejeter un contenu généré (Fonctionnalité F10)[cite: 1].
 */
public class ValidationRequestDTO {

    /** Identifiant du contenu généré (Cours ou Quiz) à évaluer. */
    @NotNull(message = "L'identifiant du contenu est obligatoire.")
    private Long contenuId;

    /** Identifiant de l'enseignant qui prend la décision. */
    @NotNull(message = "L'identifiant de l'enseignant est obligatoire.")
    private Long utilisateurId;

    /** Décision pédagogique strictement limitée à {@code VALIDE} ou {@code REJETE}[cite: 1]. */
    @NotBlank(message = "La décision est obligatoire.")
    @Pattern(regexp = "VALIDE|REJETE", message = "La décision doit être VALIDE ou REJETE.")
    private String decision;

    /** Commentaire pédagogique facultatif ou motif de rejet. */
    private String commentaire;

    /** Constructeur par défaut. */
    public ValidationRequestDTO() {
    }

    // ==================== GETTERS & SETTERS ====================

    public Long getContenuId() { return contenuId; }
    public void setContenuId(Long contenuId) { this.contenuId = contenuId; }

    public Long getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(Long utilisateurId) { this.utilisateurId = utilisateurId; }

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }

    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}