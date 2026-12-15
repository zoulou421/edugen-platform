package sn.isi.edugen.service_utilisateurs.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import sn.isi.edugen.service_utilisateurs.dtos.EvenementAuditDTO;

/**
 * Service responsable de la publication asynchrone des événements d'audit
 * sur le bus de messagerie Apache Kafka.
 *
 * Il permet de découpler la gestion métier des utilisateurs (service-utilisateurs)
 * de la journalisation historique (service-tracabilite) : si le service d'audit est
 * temporairement indisponible, les messages restent conservés dans Kafka.
 */
@Service // Déclare cette classe comme un bean Spring injectable dans les autres services
public class AuditEventProducer {

    // Logger SLF4J permettant de tracer les succès et les erreurs d'envoi dans la console
    private static final Logger log = LoggerFactory.getLogger(AuditEventProducer.class);

    // Nom exact du topic Kafka sur lequel les événements d'audit sont diffusés
    public static final String TOPIC_AUDIT = "evenements.audit";

    // Client Spring Kafka typé :
    // - Clé (String) : le nom de l'action (ex: "AFFECTATION_MATIERE")
    // - Valeur (EvenementAuditDTO) : l'objet sérialisé automatiquement en JSON
    private final KafkaTemplate<String, EvenementAuditDTO> kafkaTemplate;

    /**
     * Injection de dépendance par constructeur (bonne pratique Spring recommandée).
     * Spring Boot fournit automatiquement une instance configurée de KafkaTemplate
     * à partir des propriétés "spring.kafka.*" définies dans application.yaml.
     */
    public AuditEventProducer(KafkaTemplate<String, EvenementAuditDTO> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Construit et envoie un événement d'audit sur le topic Kafka "evenements.audit".
     *
     * @param utilisateurId Identifiant de l'utilisateur concerné par l'opération (peut être null)
     * @param action        Code de l'action réalisée (ex: "CREATION_UTILISATEUR", "AFFECTATION_MATIERE")
     * @param details       Description lisible de l'opération effectuée
     */
    public void publierEvenement(Integer utilisateurId, String action, String details) {
        // 1. Création de l'objet immuable (record) horodaté avec la source "service-utilisateurs"
        EvenementAuditDTO evenement = EvenementAuditDTO.creer(utilisateurId, action, details);

        // 2. Envoi non-bloquant (asynchrone) du message vers Kafka :
        // - Paramètre 1 : le topic cible ("evenements.audit")
        // - Paramètre 2 : la clé de partitionnement (action)
        // - Paramètre 3 : la charge utile (payload JSON de l'événement)
        kafkaTemplate.send(TOPIC_AUDIT, action, evenement)
                // 3. Callback exécuté dès que le broker Kafka accuse réception (ou échoue)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        // Journalise l'erreur sans bloquer la transaction métier de l'utilisateur
                        log.error("Échec de publication sur le topic {} : {}", TOPIC_AUDIT, ex.getMessage());
                    } else {
                        // Confirme dans les logs que le broker Kafka a bien enregistré le message
                        log.info("Événement d'audit publié [{}] : {}", action, details);
                    }
                });
    }
}