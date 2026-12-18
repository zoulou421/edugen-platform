package sn.isi.edugen.service_pedagogique.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.isi.edugen.service_pedagogique.dtos.ValidationRequestDTO;
import sn.isi.edugen.service_pedagogique.dtos.ValidationResponseDTO;
import sn.isi.edugen.service_pedagogique.entities.ContenuGenere;
import sn.isi.edugen.service_pedagogique.entities.Validation;
import sn.isi.edugen.service_pedagogique.exceptions.ResourceNotFoundException;
import sn.isi.edugen.service_pedagogique.mappers.ValidationMapper;
import sn.isi.edugen.service_pedagogique.repositories.ContenuGenereRepository;
import sn.isi.edugen.service_pedagogique.repositories.ValidationRepository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service métier gérant la validation pédagogique des contenus générés par les enseignants (F10).
 */
@Service
@Transactional
public class ValidationService {

    /** Repository JPA pour la table {@code validation}. */
    private final ValidationRepository validationRepository;

    /** Repository JPA pour mettre à jour le statut du {@link ContenuGenere} évalué. */
    private final ContenuGenereRepository contenuRepository;

    /** Mapper convertissant {@link Validation} en {@link ValidationResponseDTO}. */
    private final ValidationMapper validationMapper;

    public ValidationService(ValidationRepository validationRepository,
                             ContenuGenereRepository contenuRepository,
                             ValidationMapper validationMapper) {
        this.validationRepository = validationRepository;
        this.contenuRepository = contenuRepository;
        this.validationMapper = validationMapper;
    }

    /**
     * Enregistre une décision de validation ({@code VALIDE} ou {@code REJETE}) et
     * met automatiquement à jour le statut du contenu généré associé.
     *
     * @param requestDTO données de la décision pédagogique
     * @return DTO de la validation enregistrée
     */
    public ValidationResponseDTO validerContenu(ValidationRequestDTO requestDTO) {
        ContenuGenere contenu = contenuRepository.findById(requestDTO.getContenuId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Contenu généré introuvable avec l'ID : " + requestDTO.getContenuId()));

        Validation validation = new Validation();                     // Instancie l'entité Validation
        validation.setContenuGenere(contenu);                         // Associe le contenu évalué
        validation.setUtilisateurId(requestDTO.getUtilisateurId());   // Enseignant validateur
        validation.setDecision(requestDTO.getDecision());             // VALIDE ou REJETE
        validation.setCommentaire(requestDTO.getCommentaire());       // Commentaire ou motif

        // Synchronise le statut du contenu généré avec la décision de l'enseignant
        contenu.setStatut(requestDTO.getDecision());
        contenuRepository.save(contenu);

        Validation saved = validationRepository.save(validation);
        return validationMapper.toResponseDTO(saved);
    }

    /**
     * Récupère l'historique des validations d'un contenu généré.
     *
     * @param contenuId identifiant du contenu généré
     * @return liste des validations triées de la plus récente à la plus ancienne
     */
    @Transactional(readOnly = true)
    public List<ValidationResponseDTO> getByContenuId(Long contenuId) {
        return validationRepository.findByContenuGenereIdOrderByDateValidationDesc(contenuId).stream()
                .map(validationMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupère toutes les validations réalisées par un enseignant donné.
     *
     * @param utilisateurId identifiant de l'enseignant
     * @return liste des validations effectuées
     */
    @Transactional(readOnly = true)
    public List<ValidationResponseDTO> getByUtilisateurId(Long utilisateurId) {
        return validationRepository.findByUtilisateurId(utilisateurId).stream()
                .map(validationMapper::toResponseDTO)
                .collect(Collectors.toList());
    }
}