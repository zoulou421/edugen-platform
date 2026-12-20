package sn.isi.edugen.service_quiz.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import sn.isi.edugen.service_quiz.clients.OllamaClient;
import sn.isi.edugen.service_quiz.clients.RagClient;
import sn.isi.edugen.service_quiz.dtos.CorrectionRequest;
import sn.isi.edugen.service_quiz.dtos.CorrectionResponse;
import sn.isi.edugen.service_quiz.dtos.EvenementAuditDTO;
import sn.isi.edugen.service_quiz.dtos.QuizGenerationRequest;
import sn.isi.edugen.service_quiz.dtos.QuizResponse;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class QuizServiceImpl implements QuizService {

    private static final Logger log = LoggerFactory.getLogger(QuizServiceImpl.class);

    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final RagClient ragClient;
    private final OllamaClient ollamaClient;

    @Value("${edugen.kafka.topic-audit}")
    private String topicAudit;

    public QuizServiceImpl(
            ObjectMapper objectMapper,
            KafkaTemplate<String, Object> kafkaTemplate,
            RagClient ragClient,
            OllamaClient ollamaClient) {
        this.objectMapper = objectMapper;
        this.kafkaTemplate = kafkaTemplate;
        this.ragClient = ragClient;
        this.ollamaClient = ollamaClient;
    }

    @Override
    public QuizResponse genererQuiz(QuizGenerationRequest request) {
        int nbQuestions = request.nbQuestions() != null ? request.nbQuestions() : 5;
        String type = (request.type() != null && !request.type().isBlank()) ? request.type().toUpperCase() : "QUIZ";
        String niveau = (request.niveau() != null && !request.niveau().isBlank()) ? request.niveau() : "Licence";

        // 1. Recherche des extraits dans service-rag (CQ4)
        List<Map<String, Object>> fragments = ragClient.rechercherFragments(request.matiereId(), request.theme(), 5);
        if (fragments.isEmpty()) {
            return new QuizResponse(
                    "insuffisant",
                    "Les ressources disponibles pour cette matière ne permettent pas de générer un quiz sur ce thème.",
                    null,
                    type,
                    List.of(),
                    List.of()
            );
        }

        // 2. Construction du prompt structuré en 4 blocs
        String prompt = construirePrompt(fragments, request.theme(), type, niveau, nbQuestions);

        // 3. Appel à Ollama avec jusqu'à 2 tentatives pour respecter le schéma CQ3
        for (int tentative = 1; tentative <= 2; tentative++) {
            try {
                String jsonBrut = ollamaClient.genererJson(prompt);
                QuizResponse quiz = objectMapper.readValue(jsonBrut, QuizResponse.class);
                if (estValide(quiz, fragments.size())) {
                    publierAudit(
                            "GENERATION_QUIZ",
                            1L,
                            "Quiz généré : " + quiz.titre() + " (" + quiz.questions().size() + " questions)"
                    );
                    return quiz;
                }
                log.warn("Réponse Ollama non conforme au schéma CQ3 (tentative {})", tentative);
            } catch (Exception e) {
                log.warn("Erreur lors du parsing ou de la validation du quiz (tentative {}) : {}", tentative, e.getMessage());
            }
        }

        return new QuizResponse(
                "insuffisant",
                "Impossible de générer un quiz conforme au schéma JSON attendu après 2 tentatives.",
                null,
                type,
                List.of(),
                List.of()
        );
    }

    @Override
    public CorrectionResponse corrigerQuiz(CorrectionRequest request) {
        Map<Integer, String> reponsesApprenant = new HashMap<>();
        for (CorrectionRequest.ReponseSoumiseDto r : request.reponses()) {
            reponsesApprenant.put(r.ordre(), r.texteSelectionne());
        }

        int score = 0;
        List<CorrectionResponse.DetailCorrectionDto> details = new ArrayList<>();

        for (QuizResponse.QuestionDto q : request.questionsRef()) {
            String choix = reponsesApprenant.getOrDefault(q.ordre(), "");
            String bonneReponse = q.reponses().stream()
                    .filter(QuizResponse.ReponseOptionDto::estCorrecte)
                    .map(QuizResponse.ReponseOptionDto::texte)
                    .findFirst()
                    .orElse("");

            boolean estCorrecte = !choix.isBlank() && choix.equalsIgnoreCase(bonneReponse);
            if (estCorrecte) {
                score++;
            }

            details.add(new CorrectionResponse.DetailCorrectionDto(
                    q.ordre(),
                    q.enonce(),
                    choix,
                    bonneReponse,
                    estCorrecte
            ));
        }

        publierAudit(
                "CORRECTION_QUIZ",
                1L,
                "Quiz ID=" + request.quizId() + " corrigé : " + score + "/" + request.questionsRef().size()
        );

        return new CorrectionResponse(request.quizId(), score, request.questionsRef().size(), details);
    }

    private String construirePrompt(
            List<Map<String, Object>> fragments,
            String theme,
            String type,
            String niveau,
            int nbQuestions) {
        StringBuilder sb = new StringBuilder();
        sb.append("Tu es un enseignant expert. Génère uniquement du JSON valide, sans texte autour.\n");
        sb.append("Utilise EXCLUSIVEMENT les extraits numérotés ci-dessous. Si les extraits sont insuffisants, réponds : {\"statut\":\"insuffisant\",\"message\":\"...\"}.\n\n");
        sb.append("EXTRAITS :\n");
        for (int i = 0; i < fragments.size(); i++) {
            sb.append("[").append(i + 1).append("] ").append(fragments.get(i).getOrDefault("contenu", "")).append("\n");
        }
        sb.append("\nDEMANDE :\n");
        sb.append("Thème : ").append(theme)
                .append("\nType : ").append(type)
                .append("\nNiveau : ").append(niveau)
                .append("\nNombre de questions : ").append(nbQuestions)
                .append("\n\n");
        sb.append("FORMAT JSON ATTENDU :\n");
        sb.append("""
                {
                  "statut": "ok",
                  "titre": "...",
                  "type": "QUIZ",
                  "questions": [
                    {
                      "ordre": 1,
                      "type": "QCM",
                      "enonce": "...",
                      "reponses": [
                        {"texte": "...", "estCorrecte": true},
                        {"texte": "...", "estCorrecte": false},
                        {"texte": "...", "estCorrecte": false}
                      ]
                    }
                  ],
                  "sources": [1, 2]
                }
                """);
        return sb.toString();
    }

    private boolean estValide(QuizResponse quiz, int nbFragments) {
        if (quiz == null) {
            return false;
        }
        if ("insuffisant".equalsIgnoreCase(quiz.statut())) {
            return true;
        }
        if (!"ok".equalsIgnoreCase(quiz.statut())) {
            return false;
        }
        if (quiz.questions() == null || quiz.questions().isEmpty()) {
            return false;
        }

        for (QuizResponse.QuestionDto q : quiz.questions()) {
            if (q.reponses() == null || q.reponses().size() < 2) {
                return false;
            }
            long nbBonnes = q.reponses().stream()
                    .filter(QuizResponse.ReponseOptionDto::estCorrecte)
                    .count();
            if (nbBonnes != 1) {
                return false;
            }
        }

        if (quiz.sources() != null) {
            for (int src : quiz.sources()) {
                if (src < 1 || src > nbFragments) {
                    return false;
                }
            }
        }
        return true;
    }

    private void publierAudit(String action, Long utilisateurId, String details) {
        try {
            kafkaTemplate.send(topicAudit, new EvenementAuditDTO(action, utilisateurId, details, Instant.now()));
        } catch (Exception e) {
            log.warn("Impossible de publier l'événement d'audit Kafka : {}", e.getMessage());
        }
    }
}