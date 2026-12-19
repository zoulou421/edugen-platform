package sn.isi.edugen.service_generation.events;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Producteur Kafka chargé de publier les événements d'audit de {@code service-generation}
 * dans le sujet {@code evenements.audit} (fonctionnalité <b>F13</b>).
 *
 * <p>Les erreurs de publication Kafka sont interceptées et journalisées localement afin
 * de ne jamais bloquer la réponse principale renvoyée à l'apprenant (F7 / F8).</p>
 */
@Component
public class AuditEventProducer {

    private static final Logger log = LoggerFactory.getLogger(AuditEventProducer.class);
    private static final String TOPIC_AUDIT = "evenements.audit";
    private static final String SERVICE_SOURCE = "service-generation";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    /**
     * Injection de dépendances par constructeur (Java 21 pur, sans Lombok).
     *
     * @param kafkaTemplate modèle Spring Kafka utilisant les sérialiseurs String de {@code application.yaml}
     * @param objectMapper  parseur JSON Jackson utilisé pour sérialiser l'événement en JSON
     */
    public AuditEventProducer(KafkaTemplate<String, String> kafkaTemplate,
                              ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Publie un événement d'audit sur le sujet {@code evenements.audit}.
     *
     * @param typeEvenement type d'action ({@code "GENERATION_REPONSE"}, {@code "GENERATION_COURS"})
     * @param utilisateurId identifiant de l'utilisateur concerné
     * @param statut        statut ({@code "SUCCES"}, {@code "INSUFFISANT"} ou {@code "ERREUR"})
     * @param message       description courte et claire de l'événement
     */
    public void publierEvenement(String typeEvenement,
                                 Integer utilisateurId,
                                 String statut,
                                 String message) {
        AuditEventDto event = new AuditEventDto(
                SERVICE_SOURCE,
                typeEvenement,
                utilisateurId,
                statut,
                message
        );

        try {
            String payloadJson = objectMapper.writeValueAsString(event);
            String key = (utilisateurId != null) ? String.valueOf(utilisateurId) : "system";
            kafkaTemplate.send(TOPIC_AUDIT, key, payloadJson);
            log.info("Événement d'audit publié sur {} : type={}, statut={}",
                    TOPIC_AUDIT, typeEvenement, statut);
        } catch (JsonProcessingException ex) {
            log.error("Échec de sérialisation JSON de l'événement d'audit : {}", ex.getMessage());
        } catch (Exception ex) {
            log.warn("Impossible de publier l'événement d'audit sur Kafka ({}) : {}",
                    TOPIC_AUDIT, ex.getMessage());
        }
    }
}