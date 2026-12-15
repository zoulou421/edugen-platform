package sn.isi.edugen.service_utilisateurs.dtos;

import sn.isi.edugen.service_utilisateurs.entities.Matiere;

/**
 * Objet de transfert de données (DTO de sortie) exposant les informations d'une matière
 * pédagogique aux clients de l'API REST (application web Angular et microservices tiers).
 *
 * Rôle architectural :
 * 1. Garantir une sérialisation JSON propre et maîtrisée sans risque de récursion infinie
 *    liée aux relations bidirectionnelles JPA (notamment la relation ManyToMany avec Utilisateur).
 * 2. Alimenter les référentiels pédagogiques côté frontend (menus déroulants de sélection de matière
 *    lors du chargement documentaire F3, de la génération de cours F8 ou de quiz F9).
 *
 * @param id          Identifiant technique unique de la matière dans PostgreSQL
 * @param intitule    Intitulé de la matière pédagogique
 * @param description Description pédagogique associée à la matière
 */
public record MatiereResponse(
        Integer id,
        String intitule,
        String description
) {
    /**
     * Convertit une entité persistante {@link Matiere} en DTO de réponse {@link MatiereResponse}.
     *
     * @param matiere L'entité JPA extraite de PostgreSQL
     * @return Le DTO prêt à être sérialisé en JSON par Jackson
     */
    public static MatiereResponse fromEntity(Matiere matiere) {
        return new MatiereResponse(
                matiere.getId(),
                matiere.getIntitule(),
                matiere.getDescription()
        );
    }
}