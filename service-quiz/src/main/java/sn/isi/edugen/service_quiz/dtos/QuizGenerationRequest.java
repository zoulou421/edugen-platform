package sn.isi.edugen.service_quiz.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Requête de génération automatique d'un quiz ou d'une évaluation (F9)
 * à partir des ressources pédagogiques indexées dans service-rag.
 */
public record QuizGenerationRequest(
        @NotNull(message = "L'identifiant de la matière est obligatoire.")
        Long matiereId,

        @NotBlank(message = "Le thème du quiz est obligatoire.")
        String theme,

        String type,          // "QUIZ" ou "EVALUATION" (défaut : "QUIZ")
        String niveau,        // ex. "Licence 3"

        @Min(value = 1, message = "Le nombre minimal de questions est 1.")
        @Max(value = 20, message = "Le nombre maximal de questions est 20.")
        Integer nbQuestions
) {}