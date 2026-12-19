package sn.isi.edugen.service_generation.services;

import sn.isi.edugen.service_generation.dtos.ConfigurationMoteurIaDto;

/**
 * Interface de la couche métier dédiée à la gestion de la configuration du moteur d'IA
 * (fonctionnalité <b>F15</b> du mémoire).
 *
 * <p>Permet à l'administrateur de consulter et de modifier les paramètres techniques du
 * pipeline RAG stockés dans la table {@code configuration_moteur_ia} (Tableau 27.1).</p>
 */
public interface ConfigurationMoteurIaService {

    /**
     * Récupère la configuration active la plus récente du moteur d'IA.
     *
     * @return le DTO {@link ConfigurationMoteurIaDto} correspondant à la configuration en vigueur
     */
    ConfigurationMoteurIaDto getConfigurationActive();

    /**
     * Enregistre une nouvelle configuration du moteur d'IA (ou met à jour la configuration existante).
     *
     * @param dto les nouveaux paramètres validés saisis par l'administrateur
     * @return la configuration sauvegardée avec son identifiant et sa date de mise à jour
     */
    ConfigurationMoteurIaDto sauvegarderConfiguration(ConfigurationMoteurIaDto dto);
}