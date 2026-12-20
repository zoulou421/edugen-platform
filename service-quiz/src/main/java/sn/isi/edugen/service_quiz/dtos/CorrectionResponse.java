package sn.isi.edugen.service_quiz.dtos;

import java.util.List;

/**
 * Résultat détaillé de la correction automatique d'un quiz (F12).
 */
public record CorrectionResponse(
        Long quizId,
        int score,
        int noteMax,
        List<DetailCorrectionDto> details
) {
    /**
     * Détail de la correction question par question.
     */
    public record DetailCorrectionDto(
            int ordre,
            String enonce,
            String reponseApprenant,
            String bonneReponse,
            boolean estCorrecte
    ) {}
}