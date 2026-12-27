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
        String type = (request.type() != null && !request.type().isBlank())
                ? request.type().toUpperCase()
                : "QUIZ";
        String niveau = (request.niveau() != null && !request.niveau().isBlank())
                ? request.niveau()
                : "Licence";

        List<Map<String, Object>> fragments =
                ragClient.rechercherFragments(request.matiereId(), request.theme(), 5);

        if (fragments == null || fragments.isEmpty()) {
            return reponseInsuffisante(
                    "Les ressources disponibles pour cette matière ne permettent pas de générer un quiz sur ce thème.",
                    type);
        }

        String prompt = construirePrompt(fragments, request.theme(), type, niveau, nbQuestions);

        for (int tentative = 1; tentative <= 2; tentative++) {
            try {
                String jsonBrut = ollamaClient.genererJson(prompt);
                log.debug("Réponse brute Ollama (tentative {}) : {}", tentative, jsonBrut);

                QuizResponse quiz = objectMapper.readValue(jsonBrut, QuizResponse.class);
                quiz = normaliserSources(quiz, fragments.size());

                String raisonEchec = verifierValidite(quiz);
                if (raisonEchec == null) {
                    // Le modèle peut répondre "insuffisant" : pas de questions à compter
                    if ("insuffisant".equalsIgnoreCase(quiz.statut())) {
                        return reponseInsuffisante(quiz.message(), type);
                    }
                    publierAudit(
                            "GENERATION_QUIZ",
                            1L,
                            "Quiz généré : " + quiz.titre() + " (" + quiz.questions().size() + " questions)");
                    return quiz;
                }
                log.warn("Réponse Ollama non conforme au schéma CQ3 (tentative {}) : {} | JSON={}",
                        tentative, raisonEchec, jsonBrut);
            } catch (Exception e) {
                log.warn("Erreur lors du parsing ou de la validation du quiz (tentative {})",
                        tentative, e);
            }
        }

        return reponseInsuffisante(
                "Impossible de générer un quiz conforme au schéma JSON attendu après 2 tentatives.",
                type);
    }

    @Override
    public CorrectionResponse corrigerQuiz(CorrectionRequest request) {
        Map<Integer, String> reponsesApprenant = new HashMap<>();
        if (request.reponses() != null) {
            for (CorrectionRequest.ReponseSoumiseDto r : request.reponses()) {
                reponsesApprenant.put(r.ordre(), r.texteSelectionne());
            }
        }

        List<QuizResponse.QuestionDto> questions =
                request.questionsRef() != null ? request.questionsRef() : List.of();

        int score = 0;
        List<CorrectionResponse.DetailCorrectionDto> details = new ArrayList<>();

        for (QuizResponse.QuestionDto q : questions) {
            String choix = reponsesApprenant.get(q.ordre());
            if (choix == null) {
                choix = "";
            }

            String bonneReponse = q.reponses().stream()
                    .filter(QuizResponse.ReponseOptionDto::estCorrecte)
                    .map(QuizResponse.ReponseOptionDto::texte)
                    .findFirst()
                    .orElse("");

            boolean estCorrecte = !choix.isBlank() && choix.trim().equalsIgnoreCase(bonneReponse.trim());
            if (estCorrecte) {
                score++;
            }

            details.add(new CorrectionResponse.DetailCorrectionDto(
                    q.ordre(),
                    q.enonce(),
                    choix,
                    bonneReponse,
                    estCorrecte));
        }

        publierAudit(
                "CORRECTION_QUIZ",
                1L,
                "Quiz ID=" + request.quizId() + " corrigé : " + score + "/" + questions.size());

        return new CorrectionResponse(request.quizId(), score, questions.size(), details);
    }

    private QuizResponse reponseInsuffisante(String message, String type) {
        return new QuizResponse("insuffisant", message, null, type, List.of(), List.of());
    }

    private String construirePrompt(
            List<Map<String, Object>> fragments,
            String theme,
            String type,
            String niveau,
            int nbQuestions) {
        StringBuilder sb = new StringBuilder();
        sb.append("Tu es un enseignant expert. Réponds UNIQUEMENT avec un objet JSON valide, sans texte avant ni après.\n");
        sb.append("Utilise EXCLUSIVEMENT les extraits numérotés de 1 à ").append(fragments.size()).append(" ci-dessous.\n");
        sb.append("Si les extraits sont insuffisants, réponds : {\"statut\":\"insuffisant\",\"message\":\"...\",\"titre\":null,\"type\":\"")
                .append(type).append("\",\"questions\":[],\"sources\":[]}.\n");
        sb.append("RÈGLES STRICTES :\n");
        sb.append("- Si les extraits sont suffisants, le champ \"statut\" doit valoir exactement \"ok\".\n");
        sb.append("- Génère exactement ").append(nbQuestions).append(" questions QCM.\n");
        sb.append("- Chaque question doit avoir 3 réponses possibles avec EXACTEMENT UNE seule réponse ayant \"estCorrecte\": true et les autres à false.\n");
        sb.append("- Le tableau \"sources\" doit contenir uniquement des entiers compris entre 1 et ")
                .append(fragments.size()).append(".\n\n");

        sb.append("EXTRAITS :\n");
        for (int i = 0; i < fragments.size(); i++) {
            sb.append("[").append(i + 1).append("] ")
                    .append(fragments.get(i).getOrDefault("contenu", ""))
                    .append("\n");
        }

        sb.append("\nDEMANDE :\n");
        sb.append("Thème : ").append(theme)
                .append("\nType : ").append(type)
                .append("\nNiveau : ").append(niveau)
                .append("\nNombre de questions : ").append(nbQuestions)
                .append("\n\n");

        sb.append("FORMAT JSON ATTENDU :\n");
        sb.append("{\n")
                .append("  \"statut\": \"ok\",\n")
                .append("  \"titre\": \"...\",\n")
                .append("  \"type\": \"").append(type).append("\",\n")
                .append("  \"questions\": [\n")
                .append("    {\n")
                .append("      \"ordre\": 1,\n")
                .append("      \"type\": \"QCM\",\n")
                .append("      \"enonce\": \"...\",\n")
                .append("      \"reponses\": [\n")
                .append("        {\"texte\": \"...\", \"estCorrecte\": true},\n")
                .append("        {\"texte\": \"...\", \"estCorrecte\": false},\n")
                .append("        {\"texte\": \"...\", \"estCorrecte\": false}\n")
                .append("      ]\n")
                .append("    }\n")
                .append("  ],\n")
                .append("  \"sources\": [1, 2]\n")
                .append("}\n");
        return sb.toString();
    }

    private QuizResponse normaliserSources(QuizResponse quiz, int nbFragments) {
        if (quiz == null) {
            return null;
        }
        List<Integer> sourcesValides = quiz.sources() == null
                ? List.of()
                : quiz.sources().stream()
                .filter(src -> src != null && src >= 1 && src <= nbFragments)
                .distinct()
                .toList();
        return new QuizResponse(
                quiz.statut(),
                quiz.message(),
                quiz.titre(),
                quiz.type(),
                quiz.questions(),
                sourcesValides);
    }

    private String verifierValidite(QuizResponse quiz) {
        if (quiz == null) {
            return "quiz null";
        }
        if ("insuffisant".equalsIgnoreCase(quiz.statut())) {
            return null;
        }
        if (!"ok".equalsIgnoreCase(quiz.statut())) {
            return "statut invalide : " + quiz.statut();
        }
        if (quiz.questions() == null || quiz.questions().isEmpty()) {
            return "liste questions vide";
        }

        for (QuizResponse.QuestionDto q : quiz.questions()) {
            if (q == null) {
                return "question null";
            }
            if (q.reponses() == null || q.reponses().size() < 2) {
                return "question " + q.ordre() + " a moins de 2 réponses";
            }
            long nbBonnes = q.reponses().stream()
                    .filter(QuizResponse.ReponseOptionDto::estCorrecte)
                    .count();
            if (nbBonnes != 1) {
                return "question " + q.ordre() + " a " + nbBonnes + " bonne(s) réponse(s) au lieu de 1";
            }
        }

        return null;
    }

    private void publierAudit(String action, Long utilisateurId, String details) {
        try {
            kafkaTemplate.send(topicAudit, new EvenementAuditDTO(action, utilisateurId, details, Instant.now()));
        } catch (Exception e) {
            log.warn("Impossible de publier l'événement d'audit Kafka : {}", e.getMessage());
        }
    }
}