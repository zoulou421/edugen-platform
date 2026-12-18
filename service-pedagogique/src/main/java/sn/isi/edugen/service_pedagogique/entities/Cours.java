package sn.isi.edugen.service_pedagogique.entities;

import jakarta.persistence.*;

/**
 * Entité JPA représentant un cours pédagogique généré par l'IA (F8).
 * <p>
 * Hérite de {@link ContenuGenere} : sa clé primaire {@code id} est à la fois
 * clé primaire et clé étrangère vers {@code contenu_genere.id} (Figure 10)[cite: 5].
 * </p>
 */
@Entity // Entité JPA fille
@Table(name = "cours") // Nom de la table dans PostgreSQL (Figure 10)[cite: 5]
@PrimaryKeyJoinColumn(name = "id") // Partage la même colonne id que la table mère contenu_genere[cite: 5]
public class Cours extends ContenuGenere {

    /** Contenu complet structuré du cours généré (Markdown ou texte riche). */
    @Column(nullable = false, columnDefinition = "TEXT") // Colonne contenu (Figure 10)[cite: 5]
    private String contenu;

    /** Niveau académique visé par le cours (ex: "Licence 2", "Master 1"). */
    @Column(length = 100) // Colonne niveau (Figure 10)[cite: 5]
    private String niveau;

    /** Constructeur par défaut requis par JPA/Hibernate. */
    public Cours() {
        super(); // Appelle le constructeur de ContenuGenere
    }

    // ==================== GETTERS & SETTERS ====================

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }
}