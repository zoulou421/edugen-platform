package sn.isi.edugen.service_utilisateurs.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Objet de transfert de données (DTO d'entrée) représentant la requête de création
 * ou de mise à jour d'une matière pédagogique dans EduGen.
 *
 * Rôle architectural :
 * 1. Découpler le contrat d'interface REST (JSON exposé aux clients Angular) du modèle
 *    de persistance interne (entité JPA Matiere), évitant toute exposition directe de la base.
 * 2. Appliquer les règles de validation Bean Validation (Jakarta Validation) dès la couche
 *    contrôleur avant tout traitement métier (fonctionnalité F16 : gestion des matières).
 *
 * @param intitule    Intitulé officiel de la matière ou unité d'enseignement (obligatoire, max 150 caractères)
 * @param description Présentation détaillée des objectifs ou du contenu de la matière (facultatif)
 */
public record MatiereRequest(
        @NotBlank(message = "L'intitulé de la matière est obligatoire")
        @Size(max = 150, message = "L'intitulé ne doit pas dépasser 150 caractères")
        String intitule,

        String description
) {}