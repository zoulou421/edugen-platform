package sn.isi.edugen.service_generation.mappers;

import org.springframework.stereotype.Component;
import sn.isi.edugen.service_generation.dtos.ConfigurationMoteurIaDto;
import sn.isi.edugen.service_generation.entities.ConfigurationMoteurIa;

/**
 * Composant Mapper chargé de convertir les données entre l'entité JPA
 * {@link ConfigurationMoteurIa} et le DTO {@link ConfigurationMoteurIaDto}.
 *
 * <p>Correspondance avec la conception du mémoire :
 * <ul>
 *     <li><b>Fonctionnalité couverte :</b> F15 (Configurer le moteur d'intelligence artificielle).</li>
 *     <li><b>Paramètres convertis :</b> Tableau 27.1 (section 3.2.2.5) et Figure 10.</li>
 * </ul>
 * </p>
 *
 * <p><b>Choix d'architecture :</b> Ce mapper est écrit manuellement en Java 21 pur
 * (sans Lombok ni MapStruct) afin de garantir une transparence totale sur les conversions,
 * une maintenabilité simple et un contrôle précis des champs mis à jour.</p>
 */
@Component
public class ConfigurationMoteurIaMapper {

    /**
     * Convertit une entité {@link ConfigurationMoteurIa} issue de la base de données PostgreSQL
     * en un objet {@link ConfigurationMoteurIaDto} destiné à la réponse JSON de l'API REST.
     *
     * @param entity l'entité JPA récupérée depuis {@code configuration_moteur_ia}
     * @return le DTO correspondant, ou {@code null} si l'entité fournie est {@code null}
     */
    public ConfigurationMoteurIaDto toDto(ConfigurationMoteurIa entity) {
        if (entity == null) {
            return null;
        }

        ConfigurationMoteurIaDto dto = new ConfigurationMoteurIaDto();
        dto.setId(entity.getId());
        dto.setUtilisateurId(entity.getUtilisateurId());
        dto.setModeleLlm(entity.getModeleLlm());
        dto.setModeleEmbedding(entity.getModeleEmbedding());
        dto.setTailleFragment(entity.getTailleFragment());
        dto.setChevauchement(entity.getChevauchement());
        dto.setNbResultats(entity.getNbResultats());
        dto.setSeuilSimilarite(entity.getSeuilSimilarite());
        dto.setNbTentatives(entity.getNbTentatives());
        dto.setDateMiseAJour(entity.getDateMiseAJour());
        return dto;
    }

    /**
     * Convertit un {@link ConfigurationMoteurIaDto} reçu dans une requête HTTP (F15)
     * en une nouvelle entité JPA {@link ConfigurationMoteurIa} prête à être persistée.
     *
     * <p>Note : {@code id} et {@code dateMiseAJour} ne sont pas forcés ici car ils sont
     * gérés automatiquement par PostgreSQL ({@code IDENTITY}) et le hook JPA {@code @PrePersist}.</p>
     *
     * @param dto le DTO validé provenant du contrôleur REST
     * @return la nouvelle entité {@link ConfigurationMoteurIa}, ou {@code null} si le DTO est {@code null}
     */
    public ConfigurationMoteurIa toEntity(ConfigurationMoteurIaDto dto) {
        if (dto == null) {
            return null;
        }

        ConfigurationMoteurIa entity = new ConfigurationMoteurIa();
        entity.setUtilisateurId(dto.getUtilisateurId());
        entity.setModeleLlm(dto.getModeleLlm());
        entity.setModeleEmbedding(dto.getModeleEmbedding());
        entity.setTailleFragment(dto.getTailleFragment());
        entity.setChevauchement(dto.getChevauchement());
        entity.setNbResultats(dto.getNbResultats());
        entity.setSeuilSimilarite(dto.getSeuilSimilarite());
        entity.setNbTentatives(dto.getNbTentatives());
        return entity;
    }

    /**
     * Met à jour une entité {@link ConfigurationMoteurIa} existante à partir des nouvelles
     * valeurs fournies dans le {@link ConfigurationMoteurIaDto} (mise à jour F15).
     *
     * <p>L'identifiant technique {@code id} est conservé intact, et {@code dateMiseAJour}
     * sera automatiquement rafraîchie lors du {@code save()} grâce au hook JPA {@code @PreUpdate}.</p>
     *
     * @param dto    les nouvelles valeurs de configuration validées
     * @param entity l'entité existante chargée depuis la base de données à mettre à jour
     */
    public void updateEntityFromDto(ConfigurationMoteurIaDto dto, ConfigurationMoteurIa entity) {
        if (dto == null || entity == null) {
            return;
        }

        entity.setUtilisateurId(dto.getUtilisateurId());
        entity.setModeleLlm(dto.getModeleLlm());
        entity.setModeleEmbedding(dto.getModeleEmbedding());
        entity.setTailleFragment(dto.getTailleFragment());
        entity.setChevauchement(dto.getChevauchement());
        entity.setNbResultats(dto.getNbResultats());
        entity.setSeuilSimilarite(dto.getSeuilSimilarite());
        entity.setNbTentatives(dto.getNbTentatives());
    }
}