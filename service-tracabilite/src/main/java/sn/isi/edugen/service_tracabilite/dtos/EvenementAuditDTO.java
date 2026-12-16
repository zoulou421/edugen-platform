package sn.isi.edugen.service_tracabilite.dtos;

import java.time.LocalDateTime;

/**
 * Contrat d'événement (Data Transfer Object asynchrone) consommé depuis le topic Apache Kafka
 * "evenements.audit".
 *
 * Rôle architectural :
 * 1. Assurer le couplage lâche entre les microservices producteurs ("service-utilisateurs",
 *    "service-pedagogique", "service-generation", "service-quiz", "service-rag") et ce
 *    microservice consommateur ("service-tracabilite").
 * 2. Désérialiser automatiquement le message JSON entrant en un objet Java 21 immuable ("record").
 * 3. Porter la même signature de champs que le producteur afin de garantir une compatibilité
 *    totale lors de la désérialisation Jackson.
 *
 * Exemple de payload JSON reçu depuis Kafka :
 * {
 *   "utilisateurId": 1,
 *   "serviceSource": "service-utilisateurs",
 *   "action": "AFFECTATION_MATIERE",
 *   "details": "Affectation de la matière 'Architecture Microservices & IA' (ID=1) à admin@isi.sn",
 *   "dateHeure": "2026-12-16T13:30:00.123456"
 * }
 *
 * @param utilisateurId Identifiant primaire de l'utilisateur concerné dans PostgreSQL (null si action système)
 * @param serviceSource Nom technique du microservice émetteur (ex : "service-utilisateurs")
 * @param action        Code normalisé de l'opération exécutée (ex : "CREATION_UTILISATEUR")
 * @param details       Description textuelle détaillée de l'événement pour l'audit administrateur
 * @param dateHeure     Horodatage précis de création de l'événement côté producteur
 */
public record EvenementAuditDTO(
        // Référence logique vers public.utilisateur(id)
        Integer utilisateurId,

        // Nom du microservice ayant publié l'événement sur le bus Kafka
        String serviceSource,

        // Code normalisé de l'action métier réalisée
        String action,

        // Contexte complet de l'opération destiné à l'administrateur
        String details,

        // Date et heure exactes de survenue de l'événement
        LocalDateTime dateHeure
) {
}