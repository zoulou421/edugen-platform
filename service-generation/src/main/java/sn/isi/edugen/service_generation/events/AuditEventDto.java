package sn.isi.edugen.service_generation.events;

import java.time.LocalDateTime;

/**
 * DTO représentant un événement d'audit publié sur le sujet Kafka {@code evenements.audit}.
 *
 * <p>Correspondance avec la conception du mémoire :
 * <ul>
 *     <li><b>Fonctionnalité couverte :</b> F13 (Journaliser et consulter l'historique / audit).</li>
 *     <li><b>Usage :</b> Trace les générations pédagogiques réussies (F7, F8), les cas
 *     d'insuffisance documentaire (CQ3 / CQ4) et les erreurs techniques (Ollama / service-rag).</li>
 * </ul>
 * </p>
 */
public class AuditEventDto {

    private String serviceSource;
    private String typeEvenement;
    private Integer utilisateurId;
    private String statut;
    private String message;
    private LocalDateTime timestamp;

    /**
     * Constructeur par défaut requis par Jackson pour la sérialisation/désérialisation JSON.
     */
    public AuditEventDto() {
    }

    /**
     * Constructeur complet pour créer rapidement un événement d'audit horodaté.
     *
     * @param serviceSource nom du microservice émetteur ({@code "service-generation"})
     * @param typeEvenement type d'action ({@code "GENERATION_REPONSE"}, {@code "GENERATION_COURS"})
     * @param utilisateurId identifiant de l'utilisateur concerné
     * @param statut        résultat ({@code "SUCCES"}, {@code "INSUFFISANT"}, {@code "ERREUR"})
     * @param message       détail lisible de l'événement
     */
    public AuditEventDto(String serviceSource,
                         String typeEvenement,
                         Integer utilisateurId,
                         String statut,
                         String message) {
        this.serviceSource = serviceSource;
        this.typeEvenement = typeEvenement;
        this.utilisateurId = utilisateurId;
        this.statut = statut;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    // =========================================================================
    // GETTERS ET SETTERS (Java 21 pur, sans Lombok)
    // =========================================================================

    public String getServiceSource() {
        return serviceSource;
    }

    public void setServiceSource(String serviceSource) {
        this.serviceSource = serviceSource;
    }

    public String getTypeEvenement() {
        return typeEvenement;
    }

    public void setTypeEvenement(String typeEvenement) {
        this.typeEvenement = typeEvenement;
    }

    public Integer getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(Integer utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}