package sn.isi.edugen.service_utilisateurs.dtos;

import java.time.LocalDate;
import java.util.Set;

/**
 * DTO (Data Transfer Object) sortant exposant les informations publiques
 * d'un utilisateur, la liste de ses rôles ainsi que ses matières affectées
 * sous forme de réponse JSON.
 *
 * Rôle architectural :
 * 1. Isoler le modèle interne de base de données (entités JPA Utilisateur, Role et Matiere)
 *    du contrat d'interface REST exposé aux clients (Frontend Angular, Passerelle API).
 * 2. Garantir l'immuabilité des données renvoyées grâce à l'utilisation d'un "record" Java 21
 *    (tous les champs sont automatiquement private et final).
 * 3. Simplifier la structure JSON des rôles et des matières en exposant uniquement leurs
 *    représentations textuelles lisibles (Set<String>) plutôt que des objets entités complets.
 *
 * Exemple de payload JSON généré par Jackson à partir de ce record :
 * {
 *   "id": 1,
 *   "keycloakId": "3b0fce37-95d3-4459-86d0-6f2050f17c25",
 *   "nom": "EduGen",
 *   "prenom": "Admin",
 *   "email": "admin@isi.sn",
 *   "statut": "ACTIF",
 *   "dateCreation": "2026-12-06",
 *   "roles": ["ADMINISTRATEUR"],
 *   "matieres": ["INF-301 - Architecture Microservices"]
 * }
 *
 * @param id           Identifiant primaire numérique de l'utilisateur dans PostgreSQL
 * @param keycloakId   Identifiant unique UUID (claim "sub") provenant du serveur SSO Keycloak
 * @param nom          Nom de famille de l'utilisateur
 * @param prenom       Prénom(s) de l'utilisateur
 * @param email        Adresse électronique unique de l'utilisateur
 * @param statut       État administratif du compte (ex : "ACTIF", "SUSPENDU", "INACTIF")
 * @param dateCreation Date d'inscription ou de première synchronisation du profil en base
 * @param roles        Ensemble (Set) des libellés de rôles attribués (ex : "ADMINISTRATEUR", "ENSEIGNANT", "APPRENANT")
 * @param matieres     Ensemble (Set) des matières affectées à l'utilisateur (ex : "INF-301 - Architecture Microservices")
 */
public record UtilisateurResponseDTO(
        // Clé primaire interne en base de données (utilisée pour les appels REST ciblés comme /utilisateurs/{id})
        Integer id,

        // Identifiant de corrélation avec le référentiel d'identité Keycloak
        String keycloakId,

        // Nom de famille affiché dans l'interface utilisateur
        String nom,

        // Prénom affiché dans l'interface utilisateur
        String prenom,

        // Adresse email de contact et de connexion
        String email,

        // Indicateur d'état permettant au frontend de savoir si le compte est actif
        String statut,

        // Date de création sérialisée au format ISO-8601 (AAAA-MM-JJ)
        LocalDate dateCreation,

        // Collection sans doublon des noms de rôles métier pour le contrôle d'affichage côté client
        Set<String> roles,

        // Collection sans doublon des matières affectées à l'enseignant (format "CODE - LIBELLE")
        Set<String> matieres
) {}