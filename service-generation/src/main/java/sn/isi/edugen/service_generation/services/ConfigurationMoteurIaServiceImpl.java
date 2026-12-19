package sn.isi.edugen.service_generation.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.isi.edugen.service_generation.dtos.ConfigurationMoteurIaDto;
import sn.isi.edugen.service_generation.entities.ConfigurationMoteurIa;
import sn.isi.edugen.service_generation.mappers.ConfigurationMoteurIaMapper;
import sn.isi.edugen.service_generation.repositories.ConfigurationMoteurIaRepository;

/**
 * Implémentation de {@link ConfigurationMoteurIaService}.
 *
 * <p>Correspondance avec la conception du mémoire :
 * <ul>
 *     <li><b>Fonctionnalité :</b> F15 (Configurer le moteur d'intelligence artificielle).</li>
 *     <li><b>Table :</b> {@code configuration_moteur_ia} (Figure 10 &amp; Tableau 27.1).</li>
 * </ul>
 * </p>
 */
@Service
public class ConfigurationMoteurIaServiceImpl implements ConfigurationMoteurIaService {

    private final ConfigurationMoteurIaRepository configurationRepository;
    private final ConfigurationMoteurIaMapper configurationMapper;

    /**
     * Injection de dépendances par constructeur (bonne pratique Spring sans Lombok).
     *
     * @param configurationRepository repository d'accès à {@code configuration_moteur_ia}
     * @param configurationMapper     mapper entité <-> DTO
     */
    public ConfigurationMoteurIaServiceImpl(ConfigurationMoteurIaRepository configurationRepository,
                                            ConfigurationMoteurIaMapper configurationMapper) {
        this.configurationRepository = configurationRepository;
        this.configurationMapper = configurationMapper;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Si aucune ligne n'existe encore en base, retourne une configuration par défaut
     * en mémoire pour permettre au pipeline de démarrer sans erreur.</p>
     */
    @Override
    @Transactional(readOnly = true)
    public ConfigurationMoteurIaDto getConfigurationActive() {
        return configurationRepository.findTopByOrderByDateMiseAJourDescIdDesc()
                .map(configurationMapper::toDto)
                .orElseGet(this::creerConfigurationParDefaut);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Enregistre une nouvelle entrée (ou met à jour l'entrée identifiée par {@code dto.getId()})
     * afin de conserver un historique horodaté grâce à {@code @PrePersist} / {@code @PreUpdate}.</p>
     */
    @Override
    @Transactional
    public ConfigurationMoteurIaDto sauvegarderConfiguration(ConfigurationMoteurIaDto dto) {
        ConfigurationMoteurIa entity;

        if (dto.getId() != null) {
            entity = configurationRepository.findById(dto.getId())
                    .orElseGet(() -> configurationMapper.toEntity(dto));
            configurationMapper.updateEntityFromDto(dto, entity);
        } else {
            entity = configurationMapper.toEntity(dto);
        }

        ConfigurationMoteurIa sauvegardee = configurationRepository.save(entity);
        return configurationMapper.toDto(sauvegardee);
    }

    /**
     * Construit une configuration par défaut alignée sur les valeurs usuelles du Tableau 27.1
     * lorsque la table {@code configuration_moteur_ia} est encore vide.
     *
     * @return un DTO initialisé avec des paramètres cohérents par défaut
     */
    private ConfigurationMoteurIaDto creerConfigurationParDefaut() {
        ConfigurationMoteurIaDto defaut = new ConfigurationMoteurIaDto();
        defaut.setModeleLlm("llama3.2");
        defaut.setModeleEmbedding("nomic-embed-text");
        defaut.setTailleFragment(500);
        defaut.setChevauchement(50);
        defaut.setNbResultats(5);
        defaut.setSeuilSimilarite(0.65);
        defaut.setNbTentatives(3);
        return defaut;
    }
}