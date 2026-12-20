package sn.isi.edugen.service_quiz.services;

import sn.isi.edugen.service_quiz.dtos.CorrectionRequest;
import sn.isi.edugen.service_quiz.dtos.CorrectionResponse;
import sn.isi.edugen.service_quiz.dtos.QuizGenerationRequest;
import sn.isi.edugen.service_quiz.dtos.QuizResponse;

public interface QuizService {
    QuizResponse genererQuiz(QuizGenerationRequest request);
    CorrectionResponse corrigerQuiz(CorrectionRequest request);
}