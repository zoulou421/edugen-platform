package sn.isi.edugen.service_pedagogique.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import sn.isi.edugen.service_pedagogique.configs.KafkaConfig;

/**
 * Producteur Kafka chargé de publier les événements métier émis par {@code service-pedagogique}
 * vers les autres microservices de l'écosystème EduGen (RAG, IA, Notifications).
 */
@Component // Enregistre ce producteur comme Bean Spring injectable dans les services
public class PedagogiqueEventProducer {

    /** Logger SLF4J pour tracer l'envoi des événements Kafka. */
    private static final Logger log = LoggerFactory.getLogger(PedagogiqueEventProducer.class);

    /** Template Spring Kafka utilisé pour envoyer des messages sérialisés en JSON/String. */
    private final KafkaTemplate<String, String> kafkaTemplate;

    /**
     * Injection par constructeur du {@link KafkaTemplate}.
     *
     * @param kafkaTemplate template Kafka configuré par Spring Boot
     */
    public PedagogiqueEventProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Publie un événement demandant au service RAG d'indexer une nouvelle ressource pédagogique (F4).
     *
     * @param ressourceId identifiant unique de la ressource déposée
     * @param payload     contenu ou métadonnées sérialisées en JSON
     */
    public void sendRessourceIndexationEvent(Long ressourceId, String payload) {
        String key = String.valueOf(ressourceId); // Utilise l'ID comme clé pour garantir l'ordre par ressource
        log.info("Envoi Kafka -> topic={} | ressourceId={}", KafkaConfig.TOPIC_RESSOURCE_INDEXATION, key);
        kafkaTemplate.send(KafkaConfig.TOPIC_RESSOURCE_INDEXATION, key, payload); // Envoi asynchrone
    }

    /**
     * Publie un événement lorsqu'un contenu généré est validé ou rejeté par un enseignant (F10).
     *
     * @param contenuId identifiant du contenu généré
     * @param payload   détails de la validation sérialisés en JSON
     */
    public void sendContenuValidationEvent(Long contenuId, String payload) {
        String key = String.valueOf(contenuId);
        log.info("Envoi Kafka -> topic={} | contenuId={}", KafkaConfig.TOPIC_CONTENU_VALIDATION, key);
        kafkaTemplate.send(KafkaConfig.TOPIC_CONTENU_VALIDATION, key, payload);
    }

    /**
     * Publie un événement lorsqu'un contenu validé est publié officiellement aux apprenants (F17).
     *
     * @param contenuId identifiant du contenu publié
     * @param payload   détails de la publication sérialisés en JSON
     */
    public void sendContenuPublicationEvent(Long contenuId, String payload) {
        String key = String.valueOf(contenuId);
        log.info("Envoi Kafka -> topic={} | contenuId={}", KafkaConfig.TOPIC_CONTENU_PUBLICATION, key);
        kafkaTemplate.send(KafkaConfig.TOPIC_CONTENU_PUBLICATION, key, payload);
    }
}