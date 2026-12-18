package sn.isi.edugen.service_pedagogique.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO (Data Transfer Object) utilisé pour recevoir les données de création ou de mise à jour
 * d'une ressource pédagogique (Fonctionnalité F3 du mémoire EduGen).
 */
public class RessourcePedagogiqueRequestDTO {

    /** Identifiant de la matière à laquelle rattacher la ressource (obligatoire). */
    @NotNull(message = "L'identifiant de la matière est obligatoire.")
    private Long matiereId;

    /** Titre descriptif de la ressource pédagogique (ex: "Chapitre 1 - Spring Boot"). */
    @NotBlank(message = "Le titre de la ressource est obligatoire.")
    @Size(max = 255, message = "Le titre ne peut pas dépasser 255 caractères.")
    private String titre;

    /** Format du document déposé (ex: PDF, DOCX, PPTX, TXT). */
    @NotBlank(message = "Le format du fichier est obligatoire.")
    @Size(max = 50, message = "Le format ne peut pas dépasser 50 caractères.")
    private String format;

    /** Chemin physique ou URI de stockage du fichier sur le serveur. */
    @NotBlank(message = "Le chemin du fichier est obligatoire.")
    @Size(max = 500, message = "Le chemin ne peut pas dépasser 500 caractères.")
    private String chemin;

    /** Constructeur par défaut requis pour la désérialisation JSON par Jackson. */
    public RessourcePedagogiqueRequestDTO() {
    }

    // ==================== GETTERS & SETTERS ====================

    public Long getMatiereId() { return matiereId; }
    public void setMatiereId(Long matiereId) { this.matiereId = matiereId; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }

    public String getChemin() { return chemin; }
    public void setChemin(String chemin) { this.chemin = chemin; }
}