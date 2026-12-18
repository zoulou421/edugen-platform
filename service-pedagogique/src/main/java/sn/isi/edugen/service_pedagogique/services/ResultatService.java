package sn.isi.edugen.service_pedagogique.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.isi.edugen.service_pedagogique.dtos.ReponseApprenantDTO;
import sn.isi.edugen.service_pedagogique.dtos.ResultatDTO;
import sn.isi.edugen.service_pedagogique.entities.Question;
import sn.isi.edugen.service_pedagogique.entities.Quiz;
import sn.isi.edugen.service_pedagogique.entities.Reponse;
import sn.isi.edugen.service_pedagogique.entities.ReponseApprenant;
import sn.isi.edugen.service_pedagogique.entities.Resultat;
import sn.isi.edugen.service_pedagogique.exceptions.BusinessException;
import sn.isi.edugen.service_pedagogique.exceptions.ResourceNotFoundException;
import sn.isi.edugen.service_pedagogique.mappers.ResultatMapper;
import sn.isi.edugen.service_pedagogique.repositories.QuestionRepository;
import sn.isi.edugen.service_pedagogique.repositories.QuizRepository;
import sn.isi.edugen.service_pedagogique.repositories.ReponseRepository;
import sn.isi.edugen.service_pedagogique.repositories.ResultatRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service métier gérant l'enregistrement, la correction et la consultation
 * des résultats d'évaluation des apprenants (Fonctionnalité F12).
 */
@Service
@Transactional
public class ResultatService {

    /** Repository JPA pour la table {@code resultat}. */
    private final ResultatRepository resultatRepository;

    /** Repository JPA pour charger le {@link Quiz} évalué. */
    private final QuizRepository quizRepository;

    /** Repository JPA pour charger chaque {@link Question} répondue. */
    private final QuestionRepository questionRepository;

    /** Repository JPA pour charger chaque {@link Reponse} sélectionnée. */
    private final ReponseRepository reponseRepository;

    /** Mapper convertissant {@link Resultat} en {@link ResultatDTO}. */
    private final ResultatMapper resultatMapper;

    public ResultatService(ResultatRepository resultatRepository,
                           QuizRepository quizRepository,
                           QuestionRepository questionRepository,
                           ReponseRepository reponseRepository,
                           ResultatMapper resultatMapper) {
        this.resultatRepository = resultatRepository;
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.reponseRepository = reponseRepository;
        this.resultatMapper = resultatMapper;
    }

    /**
     * Enregistre le résultat d'une tentative de quiz avec le détail des réponses de l'apprenant.
     * Calcule automatiquement le numéro de tentative si non fourni.
     *
     * @param dto données du résultat soumis
     * @return DTO du résultat sauvegardé
     */
    public ResultatDTO create(ResultatDTO dto) {
        Quiz quiz = quizRepository.findById(dto.getQuizId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Quiz introuvable avec l'ID : " + dto.getQuizId()));

        Resultat resultat = new Resultat();
        resultat.setUtilisateurId(dto.getUtilisateurId()); // Apprenant concerné
        resultat.setQuiz(quiz);                            // Quiz réalisé
        resultat.setScore(dto.getScore());                 // Score total obtenu

        // Calcule automatiquement le numéro de tentative si non renseigné
        if (dto.getTentative() == null) {
            int nbTentativesExistantes = resultatRepository
                    .findByUtilisateurIdAndQuizId(dto.getUtilisateurId(), dto.getQuizId())
                    .size();
            resultat.setTentative(nbTentativesExistantes + 1);
        } else {
            resultat.setTentative(dto.getTentative());
        }

        // Convertit et attache chaque réponse détaillée de l'apprenant
        List<ReponseApprenant> reponses = new ArrayList<>();
        if (dto.getReponsesApprenant() != null) {
            for (ReponseApprenantDTO rDto : dto.getReponsesApprenant()) {
                Question question = questionRepository.findById(rDto.getQuestionId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Question introuvable avec l'ID : " + rDto.getQuestionId()));

                ReponseApprenant reponseApprenant = new ReponseApprenant();
                reponseApprenant.setResultat(resultat);          // Lien vers le résultat parent
                reponseApprenant.setQuestion(question);          // Lien vers la question
                reponseApprenant.setReponseLibre(rDto.getReponseLibre());
                reponseApprenant.setEstCorrecte(rDto.getEstCorrecte());
                reponseApprenant.setPointsObtenus(rDto.getPointsObtenus());

                // Si une option de réponse prédéfinie a été choisie, on vérifie sa cohérence
                if (rDto.getReponseId() != null) {
                    Reponse optionChoisie = reponseRepository.findById(rDto.getReponseId())
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "Réponse introuvable avec l'ID : " + rDto.getReponseId()));
                    if (!optionChoisie.getQuestion().getId().equals(question.getId())) {
                        throw new BusinessException(
                                "La réponse ID " + rDto.getReponseId()
                                        + " n'appartient pas à la question ID " + question.getId());
                    }
                    reponseApprenant.setReponseSelectionnee(optionChoisie);
                }

                reponses.add(reponseApprenant);
            }
        }
        resultat.setReponsesApprenant(reponses);

        return resultatMapper.toDTO(resultatRepository.save(resultat));
    }

    /**
     * Récupère un résultat par son identifiant.
     *
     * @param id identifiant du résultat
     * @return DTO complet du résultat
     */
    @Transactional(readOnly = true)
    public ResultatDTO getById(Long id) {
        Resultat entity = resultatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Résultat introuvable avec l'ID : " + id));
        return resultatMapper.toDTO(entity);
    }

    /**
     * Récupère l'historique paginé des résultats d'un apprenant (du plus récent au plus ancien).
     *
     * @param utilisateurId identifiant de l'apprenant
     * @param pageable      paramètres de pagination
     * @return page de DTOs
     */
    @Transactional(readOnly = true)
    public Page<ResultatDTO> getByUtilisateurId(Long utilisateurId, Pageable pageable) {
        return resultatRepository.findByUtilisateurIdOrderByDateRealisationDesc(utilisateurId, pageable)
                .map(resultatMapper::toDTO);
    }

    /**
     * Récupère toutes les tentatives d'un apprenant sur un quiz précis.
     *
     * @param utilisateurId identifiant de l'apprenant
     * @param quizId        identifiant du quiz
     * @return liste des résultats correspondants
     */
    @Transactional(readOnly = true)
    public List<ResultatDTO> getByUtilisateurAndQuiz(Long utilisateurId, Long quizId) {
        return resultatRepository.findByUtilisateurIdAndQuizId(utilisateurId, quizId).stream()
                .map(resultatMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupère tous les résultats enregistrés pour un quiz donné.
     *
     * @param quizId identifiant du quiz
     * @return liste des résultats
     */
    @Transactional(readOnly = true)
    public List<ResultatDTO> getByQuizId(Long quizId) {
        return resultatRepository.findByQuizId(quizId).stream()
                .map(resultatMapper::toDTO)
                .collect(Collectors.toList());
    }
}