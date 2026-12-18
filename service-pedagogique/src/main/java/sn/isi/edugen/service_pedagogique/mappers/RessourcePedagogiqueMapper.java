package sn.isi.edugen.service_pedagogique.mappers;

import org.springframework.stereotype.Component;
import sn.isi.edugen.service_pedagogique.dtos.RessourcePedagogiqueRequestDTO;
import sn.isi.edugen.service_pedagogique.dtos.RessourcePedagogiqueResponseDTO;
import sn.isi.edugen.service_pedagogique.entities.RessourcePedagogique;

/**
 * Composant chargé de convertir entre l'entité {@link RessourcePedagogique}
 * et ses DTOs associés ({@link RessourcePedagogiqueRequestDTO} et {@link RessourcePedagogiqueResponseDTO}).
 */
@Component // Déclare cette classe comme Bean Spring injectable dans les services
public class RessourcePedagogiqueMapper {

    /**
     * Convertit un DTO de requête en une nouvelle entité JPA {@link RessourcePedagogique}.
     *
     * @param dto données reçues depuis le contrôleur REST
     * @return entité prête à être persistée en base PostgreSQL
     */
    public RessourcePedagogique toEntity(RessourcePedagogiqueRequestDTO dto) {
        if (dto == null) { // Protection contre les références nulles
            return null;
        }
        RessourcePedagogique entity = new RessourcePedagogique(); // Instancie l'entité
        entity.setMatiereId(dto.getMatiereId());                 // Copie l'identifiant de matière
        entity.setTitre(dto.getTitre());                         // Copie le titre
        entity.setFormat(dto.getFormat());                       // Copie le format (PDF, DOCX...)
        entity.setChemin(dto.getChemin());                       // Copie le chemin de stockage
        // Le statutIndexation ("EN_ATTENTE") et dateDepot sont initialisés par défaut dans l'entité
        return entity;
    }

    /**
     * Convertit une entité JPA {@link RessourcePedagogique} en DTO de réponse pour l'API.
     *
     * @param entity entité récupérée depuis PostgreSQL
     * @return DTO formaté pour le client
     */
    public RessourcePedagogiqueResponseDTO toResponseDTO(RessourcePedagogique entity) {
        if (entity == null) { // Protection contre les références nulles
            return null;
        }
        RessourcePedagogiqueResponseDTO dto = new RessourcePedagogiqueResponseDTO(); // Instancie le DTO
        dto.setId(entity.getId());                               // Copie l'ID généré
        dto.setMatiereId(entity.getMatiereId());                 // Copie l'ID de matière
        dto.setTitre(entity.getTitre());                         // Copie le titre
        dto.setFormat(entity.getFormat());                       // Copie le format
        dto.setChemin(entity.getChemin());                       // Copie le chemin
        dto.setStatutIndexation(entity.getStatutIndexation());   // Copie le statut RAG
        dto.setDateDepot(entity.getDateDepot());                 // Copie la date de dépôt
        return dto;
    }
}