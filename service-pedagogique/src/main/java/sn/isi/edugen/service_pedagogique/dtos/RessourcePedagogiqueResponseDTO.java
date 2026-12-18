package sn.isi.edugen.service_pedagogique.dtos;

import java.time.LocalDateTime;

/**
 * DTO renvoyé par l'API REST pour représenter une ressource pédagogique enregistrée (F3).
 * Expose uniquement les champs nécessaires au client Angular ou aux autres microservices.
 */
public class RessourcePedagogiqueResponseDTO {

    /** Identifiant unique de la ressource pédagogique. */
    private Long id;

    /** Identifiant de la matière associée. */
    private Long matiereId;

    /** Titre de la ressource. */
    private String titre;

    /** Format du fichier (PDF, DOCX, etc.). */
    private String format;

    /** Chemin ou URI de stockage du document. */
    private String chemin;

    /** Statut d'indexation par le service RAG : EN_ATTENTE, INDEXEE ou ERREUR. */
    private String statutIndexation;

    /** Date et heure du dépôt de la ressource. */
    private LocalDateTime dateDepot;

    /** Constructeur par défaut requis pour la sérialisation JSON. */
    public RessourcePedagogiqueResponseDTO() {
    }

    // ==================== GETTERS & SETTERS ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getMatiereId() { return matiereId; }
    public void setMatiereId(Long matiereId) { this.matiereId = matiereId; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }

    public String getChemin() { return chemin; }
    public void setChemin(String chemin) { this.chemin = chemin; }

    public String getStatutIndexation() { return statutIndexation; }
    public void setStatutIndexation(String statutIndexation) { this.statutIndexation = statutIndexation; }

    public LocalDateTime getDateDepot() { return dateDepot; }
    public void setDateDepot(LocalDateTime dateDepot) { this.dateDepot = dateDepot; }
}