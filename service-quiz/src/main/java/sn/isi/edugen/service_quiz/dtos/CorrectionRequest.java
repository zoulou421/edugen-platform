package sn.isi.edugen.service_quiz.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Requête de correction automatique d'un quiz soumis par un apprenant (F12).
 */
public record CorrectionRequest(
        @NotNull(message = "L'identifiant du quiz est obligatoire.")
        Long quizId,

        @NotEmpty(message = "La liste des réponses soumises ne peut pas être vide.")
        List<@Valid ReponseSoumiseDto> reponses,

        @NotEmpty(message = "Les questions de référence sont obligatoires pour la correction.")
        List<QuizResponse.@Valid QuestionDto> questionsRef
) {
    /**
     * Réponse sélectionnée par l'apprenant pour une question donnée.
     */
    public record ReponseSoumiseDto(
            int ordre,
            String texteSelectionne
    ) {}
}