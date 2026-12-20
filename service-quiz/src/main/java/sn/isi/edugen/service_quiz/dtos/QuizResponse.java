package sn.isi.edugen.service_quiz.dtos;

import java.util.List;

/**
 * Réponse structurée d'un quiz ou d'une évaluation généré par le pipeline RAG + LLM.
 * Respecte strictement le schéma de validation CQ3.
 */
public record QuizResponse(
        String statut,                 // "ok" ou "insuffisant"
        String message,                // Renseigné uniquement si statut = "insuffisant"
        String titre,
        String type,                   // "QUIZ" | "EVALUATION"
        List<QuestionDto> questions,
        List<Integer> sources          // Numéros des extraits RAG utilisés (indexés à partir de 1)
) {
    /**
     * Représente une question individuelle du quiz (actuellement QCM).
     */
    public record QuestionDto(
            int ordre,
            String type,               // "QCM"
            String enonce,
            List<ReponseOptionDto> reponses
    ) {}

    /**
     * Représente une option de réponse proposée pour une question.
     */
    public record ReponseOptionDto(
            String texte,
            boolean estCorrecte
    ) {}
}