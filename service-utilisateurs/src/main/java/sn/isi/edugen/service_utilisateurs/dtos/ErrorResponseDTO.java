package sn.isi.edugen.service_utilisateurs.dtos;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO (Data Transfer Object) sortant normalisant la structure JSON de toutes
 * les réponses d'erreur HTTP renvoyées par l'API REST de "service-utilisateurs".
 *
 * Rôle architectural :
 * 1. Offrir au client Frontend (Angular) et à la Passerelle API un contrat d'erreur
 *    unique, cohérent et facilement exploitable quel que soit le type d'anomalie.
 * 2. Masquer les détails techniques internes (stack traces Java, requêtes SQL)
 *    pour renforcer la sécurité de l'application.
 * 3. Permettre le transport détaillé des erreurs de validation champ par champ
 *    via la map "details".
 *
 * Exemple de réponse JSON générée lors d'une erreur de validation (HTTP 400) :
 * {
 *   "timestamp": "2026-12-13T08:57:00.123",
 *   "status": 400,
 *   "error": "Bad Request",
 *   "message": "Erreur de validation des données fournies",
 *   "details": {
 *     "email": "Le format de l'adresse email est invalide",
 *     "nom": "Le nom est obligatoire"
 *   }
 * }
 *
 * @param timestamp Horodatage exact (date et heure) auquel l'erreur s'est produite côté serveur
 * @param status    Code de statut HTTP numérique (ex : 400, 403, 404, 409, 500)
 * @param error     Libellé officiel du statut HTTP (ex : "Bad Request", "Not Found", "Conflict")
 * @param message   Message explicatif global destiné à l'utilisateur ou au développeur client
 * @param details   Dictionnaire clé-valeur optionnel (nomDuChamp -> messageErreur) pour les erreurs de validation
 */
public record ErrorResponseDTO(

        // Instant précis de survenue de l'incident (utile pour corréler l'erreur client avec les logs serveur)
        LocalDateTime timestamp,

        // Code numérique HTTP standardisé (400 = requête invalide, 404 = introuvable, 409 = conflit/doublon, etc.)
        int status,

        // Libellé court décrivant la catégorie d'erreur HTTP (correspond à HttpStatus.getReasonPhrase())
        String error,

        // Description humaine claire de la cause de l'erreur (ex : "Utilisateur introuvable avec l'ID : 99")
        String message,

        // Map associant chaque champ invalide à son message d'erreur spécifique (null ou vide si non applicable)
        Map<String, String> details
) {}