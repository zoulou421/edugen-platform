package sn.isi.edugen.service_tracabilite.dtos;

import sn.isi.edugen.service_tracabilite.entities.Historique;

import java.time.LocalDateTime;

/**
 * Objet de transfert de données (DTO de sortie) renvoyé au format JSON par les endpoints REST
 * de consultation du journal d'audit.
 *
 * Rôle architectural :
 * 1. Protéger et découpler la couche de persistance (entité JPA {@link Historique}) de la couche
 *    d'exposition API REST (bonne pratique d'architecture en couches).
 * 2. Offrir une représentation immuable et sérialisable en JSON grâce au mot-clé "record" de Java 21.
 *
 * @param id            Identifiant unique de la ligne d'historique dans PostgreSQL
 * @param utilisateurId Identifiant de l'utilisateur lié à l'action (peut être null)
 * @param action        Code normalisé de l'opération tracée
 * @param dateHeure     Horodatage exact de l'événement
 * @param details       Description détaillée incluant le microservice émetteur
 */
public record HistoriqueResponseDTO(
        Integer id,
        Integer utilisateurId,
        String action,
        LocalDateTime dateHeure,
        String details
) {

    /**
     * Méthode fabrique statique (Mapper) convertissant une entité JPA {@link Historique}
     * en son équivalent DTO de réponse REST {@link HistoriqueResponseDTO}.
     *
     * @param entity L'entité persistée récupérée depuis PostgreSQL via le repository
     * @return Une instance immuable prête à être sérialisée en JSON par Spring WebMVC
     */
    public static HistoriqueResponseDTO fromEntity(Historique entity) {
        return new HistoriqueResponseDTO(
                entity.getId(),
                entity.getUtilisateurId(),
                entity.getAction(),
                entity.getDateHeure(),
                entity.getDetails()
        );
    }
}