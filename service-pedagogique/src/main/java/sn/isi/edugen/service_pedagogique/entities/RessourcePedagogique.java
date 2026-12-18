package sn.isi.edugen.service_pedagogique.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entité JPA représentant une ressource pédagogique déposée dans le corpus de l'établissement.
 * <p>
 * Correspond à la table {@code ressource_pedagogique} (Tableau 26, Figure 10)
 * et couvre la fonctionnalité F3 (ajout, classement, mise à jour, suppression).
 * Lors de son dépôt, un événement Kafka est envoyé sur le topic {@code ressource.chargee}
 * pour déclencher l'indexation automatique par {@code service-rag} (F4).
 * </p>
 */
@Entity // Déclare cette classe comme une entité gérée par JPA/Hibernate
@Table(name = "ressource_pedagogique") // Nom exact de la table dans PostgreSQL (Figure 10)
public class RessourcePedagogique {

    /** Clé primaire auto-incrémentée par PostgreSQL (type serial). */
    @Id // Désigne l'attribut comme clé primaire
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Délègue l'auto-incrémentation à PostgreSQL
    private Long id;

    /** Identifiant de la matière à laquelle est rattachée la ressource (FK logique vers service-utilisateurs). */
    @Column(name = "matiere_id", nullable = false) // Colonne obligatoire nommée matiere_id (Figure 10)
    private Long matiereId;

    /** Titre descriptif de la ressource pédagogique (ex: "Support Architecture Microservices"). */
    @Column(nullable = false, length = 255) // Colonne obligatoire limitée à 255 caractères
    private String titre;

    /** Format du document déposé (ex: PDF, DOCX, PPTX, TXT). */
    @Column(nullable = false, length = 50) // Colonne obligatoire nommée format (Figure 10)
    private String format;

    /** Chemin physique ou URI de stockage du fichier sur le serveur. */
    @Column(nullable = false, length = 500) // Colonne obligatoire nommée chemin (Figure 10)
    private String chemin;

    /**
     * Statut d'indexation RAG de la ressource : EN_ATTENTE, INDEXEE ou ERREUR.
     * Mis à jour après traitement par le service-rag (F4).
     */
    @Column(name = "statut_indexation", nullable = false, length = 30) // Colonne statut_indexation (Figure 10)
    private String statutIndexation = "EN_ATTENTE";

    /** Date et heure de dépôt de la ressource (pratique pour le suivi administratif F13). */
    @Column(name = "date_depot", nullable = false) // Horodatage automatique du dépôt
    private LocalDateTime dateDepot = LocalDateTime.now();

    /** Constructeur par défaut obligatoire pour JPA/Hibernate. */
    public RessourcePedagogique() {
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