package sn.isi.edugen.service_pedagogique.configs;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Configuration Apache Kafka pour {@code service-pedagogique}.
 * <p>
 * Déclare explicitement la fabrique de producteurs ({@link ProducerFactory}),
 * le {@link KafkaTemplate} et les topics métier nécessaires à la communication
 * asynchrone avec les autres microservices (RAG, génération IA, notifications).
 * </p>
 */
@Configuration // Classe de configuration Spring
public class KafkaConfig {

    /** Nom du topic émis lorsqu'une ressource pédagogique doit être indexée par le service RAG (F4). */
    public static final String TOPIC_RESSOURCE_INDEXATION = "edugen.ressource.indexation";

    /** Nom du topic émis lorsqu'un contenu généré est validé ou rejeté par un enseignant (F10). */
    public static final String TOPIC_CONTENU_VALIDATION = "edugen.contenu.validation";

    /** Nom du topic émis lorsqu'un contenu validé est publié officiellement (F17). */
    public static final String TOPIC_CONTENU_PUBLICATION = "edugen.contenu.publication";

    /** Adresse du broker Kafka (lue depuis la config ou localhost:9092 par défaut). */
    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String bootstrapServers;

    /**
     * Configure la fabrique de producteurs Kafka avec sérialisation String pour la clé et la valeur.
     *
     * @return instance de {@link ProducerFactory}
     */
    @Bean // Enregistre la fabrique dans le contexte Spring
    public ProducerFactory<String, String> producerFactory() {
        Map<String, Object> configProps = new HashMap<>();
        configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);       // Adresse du broker
        configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);   // Sérialiseur clé
        configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class); // Sérialiseur valeur
        return new DefaultKafkaProducerFactory<>(configProps);
    }

    /**
     * Expose le {@link KafkaTemplate} injectable dans {@code PedagogiqueEventProducer}.
     *
     * @return instance de {@link KafkaTemplate} prête à l'emploi
     */
    @Bean // Résout la dépendance manquante dans PedagogiqueEventProducer
    public KafkaTemplate<String, String> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }

    /**
     * Déclare le topic Kafka d'indexation des ressources pédagogiques.
     *
     * @return définition du topic {@code edugen.ressource.indexation}
     */
    @Bean
    public NewTopic ressourceIndexationTopic() {
        return TopicBuilder.name(TOPIC_RESSOURCE_INDEXATION) // Nom du topic
                .partitions(1)                               // 1 partition (dev)
                .replicas(1)                                 // 1 réplica (broker unique en local)
                .build();
    }

    /**
     * Déclare le topic Kafka de validation pédagogique des contenus.
     *
     * @return définition du topic {@code edugen.contenu.validation}
     */
    @Bean
    public NewTopic contenuValidationTopic() {
        return TopicBuilder.name(TOPIC_CONTENU_VALIDATION)
                .partitions(1)
                .replicas(1)
                .build();
    }

    /**
     * Déclare le topic Kafka de publication officielle des contenus.
     *
     * @return définition du topic {@code edugen.contenu.publication}
     */
    @Bean
    public NewTopic contenuPublicationTopic() {
        return TopicBuilder.name(TOPIC_CONTENU_PUBLICATION)
                .partitions(1)
                .replicas(1)
                .build();
    }
}