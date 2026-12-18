package sn.isi.edugen.service_pedagogique.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO représentant un cours pédagogique généré par l'IA (F8, F11)[cite: 1].
 * Sert à la fois pour l'enregistrement depuis {@code service-generation} et pour la consultation.
 */
public class CoursDTO {

    /** Identifiant unique du cours (partagé avec {@code contenu_genere.id}). */
    private Long id;

    /** Identifiant de la matière rattachée. */
    @NotNull(message = "L'identifiant de la matière est obligatoire.")
    private Long matiereId;

    /** Identifiant de l'utilisateur ayant demandé la génération du cours. */
    @NotNull(message = "L'identifiant de l'utilisateur est obligatoire.")
    private Long utilisateurId;

    /** Titre du cours généré. */
    @NotBlank(message = "Le titre du cours est obligatoire.")
    private String titre;

    /** Consigne initiale formulée par l'apprenant (F6)[cite: 1]. */
    private String consigne;

    /** Contenu complet structuré du cours (Markdown ou texte riche). */
    @NotBlank(message = "Le contenu du cours est obligatoire.")
    private String contenu;

    /** Niveau académique visé (ex: "Licence 2", "Master 1"). */
    private String niveau;

    /** Statut dans le cycle de vie : GENERE, VALIDE, REJETE ou PUBLIE[cite: 1]. */
    private String statut;

    /** Date et heure de génération par le LLM. */
    private LocalDateTime dateGeneration;

    /** Date de publication officielle par l'administrateur (F17)[cite: 1]. */
    private LocalDate datePublication;

    /** Constructeur par défaut requis par Jackson. */
    public CoursDTO() {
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

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public LocalDateTime getDateGeneration() { return dateGeneration; }
    public void setDateGeneration(LocalDateTime dateGeneration) { this.dateGeneration = dateGeneration; }

    public LocalDate getDatePublication() { return datePublication; }
    public void setDatePublication(LocalDate datePublication) { this.datePublication = datePublication; }
}