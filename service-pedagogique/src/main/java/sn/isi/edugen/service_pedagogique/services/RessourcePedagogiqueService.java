package sn.isi.edugen.service_pedagogique.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.isi.edugen.service_pedagogique.dtos.RessourcePedagogiqueRequestDTO;
import sn.isi.edugen.service_pedagogique.dtos.RessourcePedagogiqueResponseDTO;
import sn.isi.edugen.service_pedagogique.entities.RessourcePedagogique;
import sn.isi.edugen.service_pedagogique.exceptions.ResourceNotFoundException;
import sn.isi.edugen.service_pedagogique.mappers.RessourcePedagogiqueMapper;
import sn.isi.edugen.service_pedagogique.repositories.RessourcePedagogiqueRepository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service métier pour la gestion des ressources pédagogiques (Fonctionnalité F3)
 * et le suivi de leur statut d'indexation par le service RAG (F4).
 * <p>
 * Ne manipule que des DTOs en entrée et en sortie pour ne jamais exposer l'entité JPA.
 * </p>
 */
@Service // Déclare cette classe comme composant Spring de la couche métier
@Transactional // Exécute chaque méthode dans une transaction PostgreSQL
public class RessourcePedagogiqueService {

    /** Repository JPA pour l'accès à la table {@code ressource_pedagogique}. */
    private final RessourcePedagogiqueRepository ressourceRepository;

    /** Mapper chargé de convertir entre {@link RessourcePedagogique} et ses DTOs. */
    private final RessourcePedagogiqueMapper ressourceMapper;

    /**
     * Injection par constructeur des dépendances requises.
     *
     * @param ressourceRepository repository des ressources pédagogiques
     * @param ressourceMapper     mapper entité <-> DTO
     */
    public RessourcePedagogiqueService(RessourcePedagogiqueRepository ressourceRepository,
                                       RessourcePedagogiqueMapper ressourceMapper) {
        this.ressourceRepository = ressourceRepository;
        this.ressourceMapper = ressourceMapper;
    }

    /**
     * Enregistre une nouvelle ressource pédagogique.
     *
     * @param requestDTO données de la ressource à créer
     * @return DTO de la ressource créée avec son identifiant et son statut initial ({@code EN_ATTENTE})
     */
    public RessourcePedagogiqueResponseDTO create(RessourcePedagogiqueRequestDTO requestDTO) {
        RessourcePedagogique entity = ressourceMapper.toEntity(requestDTO); // Conversion DTO -> Entité
        RessourcePedagogique saved = ressourceRepository.save(entity);      // Persistance en base
        return ressourceMapper.toResponseDTO(saved);                        // Conversion Entité -> DTO
    }

    /**
     * Récupère une ressource pédagogique par son identifiant.
     *
     * @param id identifiant unique de la ressource
     * @return DTO correspondant
     * @throws ResourceNotFoundException si aucune ressource ne possède cet identifiant
     */
    @Transactional(readOnly = true) // Optimisation lecture seule
    public RessourcePedagogiqueResponseDTO getById(Long id) {
        RessourcePedagogique entity = ressourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ressource pédagogique introuvable avec l'ID : " + id));
        return ressourceMapper.toResponseDTO(entity);
    }

    /**
     * Récupère toutes les ressources pédagogiques de manière paginée.
     *
     * @param pageable paramètres de pagination et de tri
     * @return page de DTOs
     */
    @Transactional(readOnly = true)
    public Page<RessourcePedagogiqueResponseDTO> getAll(Pageable pageable) {
        return ressourceRepository.findAll(pageable)
                .map(ressourceMapper::toResponseDTO); // Transforme chaque entité de la page en DTO
    }

    /**
     * Récupère toutes les ressources rattachées à une matière donnée.
     *
     * @param matiereId identifiant de la matière
     * @return liste des DTOs associés
     */
    @Transactional(readOnly = true)
    public List<RessourcePedagogiqueResponseDTO> getByMatiereId(Long matiereId) {
        return ressourceRepository.findByMatiereId(matiereId).stream()
                .map(ressourceMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Met à jour les informations d'une ressource pédagogique existante.
     *
     * @param id         identifiant de la ressource à modifier
     * @param requestDTO nouvelles données
     * @return DTO mis à jour
     */
    public RessourcePedagogiqueResponseDTO update(Long id, RessourcePedagogiqueRequestDTO requestDTO) {
        RessourcePedagogique existing = ressourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ressource pédagogique introuvable avec l'ID : " + id));

        existing.setMatiereId(requestDTO.getMatiereId()); // Met à jour la matière
        existing.setTitre(requestDTO.getTitre());         // Met à jour le titre
        existing.setFormat(requestDTO.getFormat());       // Met à jour le format
        existing.setChemin(requestDTO.getChemin());       // Met à jour le chemin du fichier

        RessourcePedagogique updated = ressourceRepository.save(existing);
        return ressourceMapper.toResponseDTO(updated);
    }

    /**
     * Met à jour le statut d'indexation RAG d'une ressource (appelé suite à un événement Kafka ou REST).
     *
     * @param id               identifiant de la ressource
     * @param statutIndexation nouveau statut ({@code EN_ATTENTE}, {@code INDEXEE}, {@code ERREUR})
     * @return DTO mis à jour
     */
    public RessourcePedagogiqueResponseDTO updateStatutIndexation(Long id, String statutIndexation) {
        RessourcePedagogique existing = ressourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ressource pédagogique introuvable avec l'ID : " + id));
        existing.setStatutIndexation(statutIndexation); // Met à jour le statut d'indexation
        return ressourceMapper.toResponseDTO(ressourceRepository.save(existing));
    }

    /**
     * Supprime une ressource pédagogique par son identifiant.
     *
     * @param id identifiant de la ressource à supprimer
     */
    public void delete(Long id) {
        if (!ressourceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Ressource pédagogique introuvable avec l'ID : " + id);
        }
        ressourceRepository.deleteById(id); // Suppression en base
    }
}