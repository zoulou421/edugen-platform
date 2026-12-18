package sn.isi.edugen.service_pedagogique.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.isi.edugen.service_pedagogique.dtos.ReponseApprenantDTO;
import sn.isi.edugen.service_pedagogique.entities.ReponseApprenant;
import sn.isi.edugen.service_pedagogique.exceptions.ResourceNotFoundException;
import sn.isi.edugen.service_pedagogique.mappers.ReponseApprenantMapper;
import sn.isi.edugen.service_pedagogique.repositories.ReponseApprenantRepository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service métier dédié à la consultation et à l'ajustement éventuel des réponses
 * détaillées soumises par un apprenant lors d'un quiz (F12).
 */
@Service
@Transactional
public class ReponseApprenantService {

    /** Repository JPA pour la table {@code reponse_apprenant}. */
    private final ReponseApprenantRepository reponseApprenantRepository;

    /** Mapper convertissant {@link ReponseApprenant} en {@link ReponseApprenantDTO}. */
    private final ReponseApprenantMapper reponseApprenantMapper;

    public ReponseApprenantService(ReponseApprenantRepository reponseApprenantRepository,
                                   ReponseApprenantMapper reponseApprenantMapper) {
        this.reponseApprenantRepository = reponseApprenantRepository;
        this.reponseApprenantMapper = reponseApprenantMapper;
    }

    /**
     * Récupère une réponse d'apprenant par son identifiant.
     *
     * @param id identifiant unique
     * @return DTO correspondant
     */
    @Transactional(readOnly = true)
    public ReponseApprenantDTO getById(Long id) {
        ReponseApprenant entity = reponseApprenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Réponse apprenant introuvable avec l'ID : " + id));
        return reponseApprenantMapper.toDTO(entity);
    }

    /**
     * Récupère toutes les réponses détaillées associées à un résultat global donné.
     *
     * @param resultatId identifiant du résultat
     * @return liste des DTOs de réponses de l'apprenant
     */
    @Transactional(readOnly = true)
    public List<ReponseApprenantDTO> getByResultatId(Long resultatId) {
        return reponseApprenantRepository.findByResultatId(resultatId).stream()
                .map(reponseApprenantMapper::toDTO)
                .collect(Collectors.toList());
    }
}