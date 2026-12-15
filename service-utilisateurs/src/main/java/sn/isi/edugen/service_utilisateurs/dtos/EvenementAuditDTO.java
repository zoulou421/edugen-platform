package sn.isi.edugen.service_utilisateurs.dtos;

import java.time.LocalDateTime;

/**
 * Contrat d'événement (Data Transfer Object asynchrone) diffusé sur le topic Kafka
 * "evenements.audit" lorsqu'une opération sensible est exécutée dans le microservice.
 *
 * Rôle architectural :
 * 1. Définir un format de message JSON standardisé entre le producteur ("service-utilisateurs")
 *    et le consommateur ("service-tracabilite").
 * 2. Garantir l'immuabilité du message pendant sa sérialisation et son transit sur le réseau
 *    grâce à l'utilisation d'un "record" Java 21.
 * 3. Fournir tous les éléments nécessaires à l'alimentation de la table PostgreSQL
 *    "public.historique" (utilisateur_id, action, details, date_heure).
 *
 * Exemple de message JSON produit par Kafka dans le topic "evenements.audit" :
 * {
 *   "utilisateurId": 1,
 *   "serviceSource": "service-utilisateurs",
 *   "action": "AFFECTATION_MATIERE",
 *   "details": "Affectation de la matière 'Architecture Microservices & IA' (ID=1) à admin@isi.sn",
 *   "dateHeure": "2026-12-13T08:49:00.123456"
 * }
 *
 * @param utilisateurId Identifiant primaire de l'utilisateur concerné dans PostgreSQL (peut être null pour une action système)
 * @param serviceSource Nom technique du microservice émetteur (ex : "service-utilisateurs")
 * @param action        Code normalisé de l'opération effectuée (ex : "CREATION_UTILISATEUR", "AFFECTATION_MATIERE")
 * @param details       Description textuelle détaillée et lisible de l'événement pour l'audit administrateur
 * @param dateHeure     Horodatage précis (date + heure) de la survenue de l'événement
 */
public record EvenementAuditDTO(
        // Clé étrangère logique vers public.utilisateur(id) pour rattacher la trace à un compte
        Integer utilisateurId,

        // Identifiant du microservice ayant généré l'événement (utile lorsque plusieurs services écrivent dans le même topic)
        String serviceSource,

        // Type d'opération métier exécutée (correspond à la colonne "action" VARCHAR(100) de la table historique)
        String action,

        // Contexte complet de l'opération (correspond à la colonne "details" TEXT de la table historique)
        String details,

        // Instant exact de création de l'événement (correspond à la colonne "date_heure" TIMESTAMP de la table historique)
        LocalDateTime dateHeure
) {

    /**
     * Méthode fabrique statique (Static Factory Method) facilitant la création d'un événement d'audit.
     *
     * Avantages :
     * - Évite de répéter en dur le nom du service ("service-utilisateurs") à chaque appel.
     * - Capture automatiquement l'horodatage exact de l'instant présent via LocalDateTime.now().
     *
     * @param utilisateurId Identifiant de l'utilisateur concerné par l'action
     * @param action        Code de l'action réalisée
     * @param details       Description détaillée de l'opération
     * @return Une instance complète et horodatée de EvenementAuditDTO prête à être envoyée à Kafka
     */
    public static EvenementAuditDTO creer(Integer utilisateurId, String action, String details) {
        return new EvenementAuditDTO(
                utilisateurId,
                "service-utilisateurs", // Identifie automatiquement ce microservice comme source de l'événement
                action,
                details,
                LocalDateTime.now()     // Horodate l'événement à la milliseconde près au moment de sa création
        );
    }
}