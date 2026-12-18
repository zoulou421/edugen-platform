package sn.isi.edugen.service_pedagogique.entities;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Classe abstraite JPA factorisant les attributs communs à tous les contenus générés par l'IA
 * ({@link Cours} et {@link Quiz}), conformément à la Figure 9.3 et à la Figure 10 du mémoire[cite: 5].
 * <p>
 * Cycle de vie de l'attribut {@code statut} (Figure 9.3) :
 * {@code GENERE} -> validation enseignant (F10) -> {@code VALIDE} ou {@code REJETE}.
 * Seul un contenu {@code VALIDE} peut passer à {@code PUBLIE} par l'administrateur (F17)[cite: 5].
 * </p>
 */
@Entity // Entité JPA parente
@Table(name = "contenu_genere") // Table mère dans PostgreSQL (Tableau 26, Figure 10)[cite: 5]
@Inheritance(strategy = InheritanceType.JOINED) // Les tables filles (cours, quiz) partagent la même PK id que contenu_genere[cite: 5]
public abstract class ContenuGenere {

    /** Clé primaire partagée avec les tables filles {@code cours} et {@code quiz}. */
    @Id // Désigne l'identifiant unique
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-incrémentation PostgreSQL
    private Long id;

    /** Identifiant de la matière rattachée (FK logique vers service-utilisateurs). */
    @Column(name = "matiere_id", nullable = false) // Colonne matiere_id (Figure 10)[cite: 5]
    private Long matiereId;

    /** Identifiant de l'utilisateur ayant demandé la génération (FK logique vers service-utilisateurs). */
    @Column(name = "utilisateur_id", nullable = false) // Colonne utilisateur_id (Figure 10)[cite: 5]
    private Long utilisateurId;

    /** Titre du contenu pédagogique généré. */
    @Column(nullable = false, length = 255) // Colonne titre (Figure 10)[cite: 5]
    private String titre;

    /** Consigne ou requête initiale formulée par l'apprenant en langage naturel (F6). */
    @Column(columnDefinition = "TEXT") // Texte long pour la consigne (Figure 10)[cite: 5]
    private String consigne;

    /** Date et heure exactes de la génération du contenu par le LLM. */
    @Column(name = "date_generation", nullable = false) // Colonne date_generation (Figure 10)[cite: 5]
    private LocalDateTime dateGeneration = LocalDateTime.now();

    /** Statut courant dans le workflow : GENERE, VALIDE, REJETE ou PUBLIE[cite: 5]. */
    @Column(nullable = false, length = 30) // Colonne statut (Figure 10)[cite: 5]
    private String statut = "GENERE";

    /** Date de publication officielle par l'administrateur (F17) — nulle tant que non publié. */
    @Column(name = "date_publication") // Colonne date_publication (Figure 10)[cite: 5]
    private LocalDate datePublication;

    /** Constructeur par défaut requis par JPA/Hibernate. */
    protected ContenuGenere() {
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

    public LocalDateTime getDateGeneration() { return dateGeneration; }
    public void setDateGeneration(LocalDateTime dateGeneration) { this.dateGeneration = dateGeneration; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public LocalDate getDatePublication() { return datePublication; }
    public void setDatePublication(LocalDate datePublication) { this.datePublication = datePublication; }
}