package sn.isi.edugen.service_pedagogique.dtos;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO générique représentant un contenu généré ({@code Cours} ou {@code Quiz})
 * dans les listes de validation (F10), de publication (F17) ou de consultation (F11).
 */
public class ContenuGenereResponseDTO {

    /** Identifiant unique du contenu généré. */
    private Long id;

    /** Type concret du contenu : {@code COURS} ou {@code QUIZ}. */
    private String typeContenu;

    /** Identifiant de la matière rattachée (FK logique vers service-utilisateurs). */
    private Long matiereId;

    /** Identifiant de l'utilisateur ayant demandé la génération. */
    private Long utilisateurId;

    /** Titre du contenu pédagogique généré. */
    private String titre;

    /** Consigne initiale formulée par l'apprenant (F6). */
    private String consigne;

    /** Date et heure de génération par le LLM. */
    private LocalDateTime dateGeneration;

    /** Statut dans le cycle de vie : GENERE, VALIDE, REJETE ou PUBLIE. */
    private String statut;

    /** Date de publication officielle par l'administrateur (F17). */
    private LocalDate datePublication;

    /** Constructeur par défaut requis pour la sérialisation JSON par Jackson. */
    public ContenuGenereResponseDTO() {
    }

    // ==================== GETTERS & SETTERS ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTypeContenu() { return typeContenu; }
    public void setTypeContenu(String typeContenu) { this.typeContenu = typeContenu; }

    public Long getMatiereId() { return matiereId; }
    public void setMatiereId(Long matiereId) { this.matiereId = matiereId; }

    public Long getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(Long utilisateurId) { this.utilisateurId = utilisateurId; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getConsigne() { return consigne; }
    public void setConsigne(String consigne) { this.consigne = consigne; }

    public LocalDateTime getDateGeneration() { return dateGeneration; }
    public void setDateGeneration(LocalDateTime dateGeneration) { this.dateGeneration = dateGeneration; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public LocalDate getDatePublication() { return datePublication; }
    public void setDatePublication(LocalDate datePublication) { this.datePublication = datePublication; }
}
