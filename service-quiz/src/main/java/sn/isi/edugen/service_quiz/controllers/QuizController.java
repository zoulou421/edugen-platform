package sn.isi.edugen.service_quiz.controllers;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sn.isi.edugen.service_quiz.dtos.CorrectionRequest;
import sn.isi.edugen.service_quiz.dtos.CorrectionResponse;
import sn.isi.edugen.service_quiz.dtos.QuizGenerationRequest;
import sn.isi.edugen.service_quiz.dtos.QuizResponse;
import sn.isi.edugen.service_quiz.services.QuizService;

/**
 * Contrôleur REST exposant les fonctionnalités de génération automatique de quiz (F9)
 * et de correction automatique (F12).
 */
@RestController
@RequestMapping("/api/v1/quiz")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    /**
     * F9 : Génère automatiquement un quiz ou une évaluation via le pipeline RAG + LLM.
     */
    @PostMapping("/generer")
    public ResponseEntity<QuizResponse> genererQuiz(@Valid @RequestBody QuizGenerationRequest request) {
        return ResponseEntity.ok(quizService.genererQuiz(request));
    }

    /**
     * F12 : Corrige automatiquement les réponses soumises par un apprenant.
     */
    @PostMapping("/corriger")
    public ResponseEntity<CorrectionResponse> corrigerQuiz(@Valid @RequestBody CorrectionRequest request) {
        return ResponseEntity.ok(quizService.corrigerQuiz(request));
    }
}