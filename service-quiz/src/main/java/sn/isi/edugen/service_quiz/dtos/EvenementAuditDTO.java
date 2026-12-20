package sn.isi.edugen.service_quiz.dtos;

import java.time.Instant;

/**
 * DTO publié sur le topic Kafka "evenements.audit" pour la traçabilité.
 * Utilise le champ "action" afin d'être correctement interprété par service-tracabilite.
 */
public record EvenementAuditDTO(
        String action,
        Long utilisateurId,
        String details,
        Instant dateHeure
) {}