package sn.isi.edugen.service_utilisateurs.dtos;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Structure JSON normalisee pour les reponses d'erreur de l'API REST.
 */
public record ErrorResponseDTO(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        Map<String, String> details
) {}