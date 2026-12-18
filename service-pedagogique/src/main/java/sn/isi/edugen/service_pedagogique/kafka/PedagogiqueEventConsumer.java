package sn.isi.edugen.service_pedagogique.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import sn.isi.edugen.service_pedagogique.services.RessourcePedagogiqueService;

/**
 * Consommateur Kafka écoutant les événements asynchrones destinés à {@code service-pedagogique},
 * notamment les retours de statut d'indexation envoyés par le service RAG (F4).
 */
@Component // Composant Spring détecté automatiquement pour activer les listeners Kafka
public class PedagogiqueEventConsumer {

    /** Logger SLF4J pour tracer la réception et le traitement des messages. */
    private static final Logger log = LoggerFactory.getLogger(PedagogiqueEventConsumer.class);

    /** Service métier permettant de mettre à jour le statut d'indexation d'une ressource. */
    private final RessourcePedagogiqueService ressourceService;

    /**
     * Injection par constructeur du {@link RessourcePedagogiqueService}.
     *
     * @param ressourceService service des ressources pédagogiques
     */
    public PedagogiqueEventConsumer(RessourcePedagogiqueService ressourceService) {
        this.ressourceService = ressourceService;
    }

    /**
     * Écoute le topic de retour d'indexation émis par le service RAG.
     * Format attendu du message : {@code "ressourceId:STATUT"} (ex: {@code "12:INDEXEE"}).
     *
     * @param message charge utile reçue depuis Kafka
     */
    @KafkaListener(
            topics = "edugen.ressource.indexation.statut",
            groupId = "service-pedagogique-group"
    )
    public void consumeIndexationStatut(String message) {
        log.info("Réception Kafka -> topic=edugen.ressource.indexation.statut | message={}", message);
        try {
            String[] parts = message.split(":"); // Découpe le message simple "id:STATUT"
            if (parts.length == 2) {
                Long ressourceId = Long.parseLong(parts[0].trim()); // Extrait l'identifiant
                String statut = parts[1].trim();                    // Extrait le nouveau statut
                ressourceService.updateStatutIndexation(ressourceId, statut); // Met à jour en base
                log.info("Statut d'indexation mis à jour pour ressourceId={} -> {}", ressourceId, statut);
            } else {
                log.warn("Format de message Kafka invalide : {}", message);
            }
        } catch (Exception e) {
            log.error("Erreur lors du traitement du message Kafka '{}' : {}", message, e.getMessage());
        }
    }
}
