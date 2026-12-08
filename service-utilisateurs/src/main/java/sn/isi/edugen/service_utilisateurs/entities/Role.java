package sn.isi.edugen.service_utilisateurs.entities;

import jakarta.persistence.*;

/**
 * Entité JPA représentant un rôle métier dans le système EduGen
 * (ex: ROLE_ADMIN, ROLE_ENSEIGNANT, ROLE_APPRENANT).
 */
@Entity
@Table(name = "role")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "libelle", length = 50, nullable = false, unique = true)
    private String libelle;

    public Role() {
    }

    public Role(String libelle) {
        this.libelle = libelle;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }
}