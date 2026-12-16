package sn.isi.edugen.service_tracabilite.consumers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import sn.isi.edugen.service_tracabilite.dtos.EvenementAuditDTO;
import sn.isi.edugen.service_tracabilite.services.HistoriqueService;

/**
 * Consommateur Apache Kafka chargé d'écouter en continu le topic "evenements.audit".
 *
 * Rôle architectural dans EduGen (Section 4.4 & Figure 14 du mémoire) :
 * 1. Implémenter la communication asynchrone pilotée par événements (Event-Driven Architecture) :
 *    lorsqu'un microservice métier exécute une action sensible, il publie un message sur Kafka
 *    sans attendre que la trace soit écrite en base (découplage temporel et haute disponibilité).
 * 2. Consommer chaque message JSON du topic "evenements.audit" au sein du groupe de consommateurs
 *    "tracabilite-group" et déléguer sa persistance transactionnelle à {@link HistoriqueService}.
 */
@Component // Enregistre ce consommateur comme un Bean géré par le conteneur Spring
public class AuditEventConsumer {

    // Logger SLF4J pour le suivi des messages reçus et le diagnostic des erreurs Kafka
    private static final Logger log = LoggerFactory.getLogger(AuditEventConsumer.class);

    // Service métier chargé de la validation et de la persistance en base PostgreSQL
    private final HistoriqueService historiqueService;

    /**
     * Injection explicite du service métier par constructeur.
     *
     * @param historiqueService Service de gestion des traces d'audit
     */
    public AuditEventConsumer(HistoriqueService historiqueService) {
        this.historiqueService = historiqueService;
    }

    /**
     * Méthode déclenchée automatiquement par Spring Kafka à chaque nouveau message publié
     * sur le topic "evenements.audit".
     *
     * Fonctionnement :
     * - Le nom du topic est lu depuis la propriété {@code app.kafka.topics.audit} (avec valeur par défaut "evenements.audit").
     * - L'identifiant du Consumer Group est lu depuis {@code spring.kafka.consumer.group-id} (par défaut "tracabilite-group").
     * - Le désérialiseur JSON de Spring Kafka convertit automatiquement la charge utile en {@link EvenementAuditDTO}.
     *
     * @param evenement L'événement d'audit désérialisé depuis le message Kafka
     */
    @KafkaListener(
            topics = "${app.kafka.topics.audit:evenements.audit}",
            groupId = "${spring.kafka.consumer.group-id:tracabilite-group}"
    )
    public void consommerEvenementAudit(EvenementAuditDTO evenement) {
        // Protection défensive : ignore un éventuel message vide (tombstone record)
        if (evenement == null) {
            log.warn("Message d'audit nul reçu depuis le topic Kafka — ignoré.");
            return;
        }

        // Trace de débogage affichant les métadonnées de l'événement entrant
        log.debug("Réception d'un événement d'audit Kafka : source={}, action={}, utilisateurId={}",
                evenement.serviceSource(), evenement.action(), evenement.utilisateurId());

        try {
            // Délègue la normalisation et la sauvegarde en base PostgreSQL au service métier
            historiqueService.enregistrerEvenement(evenement);
        } catch (Exception ex) {
            // En cas d'erreur technique (ex : base temporairement indisponible), on journalise
            // l'incident et on relance l'exception afin que Kafka ne valide pas l'offset
            // (garantit qu'aucune trace d'audit n'est perdue silencieusement)
            log.error("Échec lors de la persistance de l'événement d'audit [action={}, utilisateurId={}] : {}",
                    evenement.action(), evenement.utilisateurId(), ex.getMessage(), ex);
            throw ex;
        }
    }
}