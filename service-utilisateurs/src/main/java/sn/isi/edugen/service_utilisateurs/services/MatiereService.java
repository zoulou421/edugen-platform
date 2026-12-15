package sn.isi.edugen.service_utilisateurs.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.isi.edugen.service_utilisateurs.dtos.MatiereRequest;
import sn.isi.edugen.service_utilisateurs.dtos.MatiereResponse;
import sn.isi.edugen.service_utilisateurs.entities.Matiere;
import sn.isi.edugen.service_utilisateurs.entities.Utilisateur;
import sn.isi.edugen.service_utilisateurs.exceptions.DuplicateResourceException;
import sn.isi.edugen.service_utilisateurs.exceptions.ResourceNotFoundException;
import sn.isi.edugen.service_utilisateurs.repositories.MatiereRepository;
import sn.isi.edugen.service_utilisateurs.repositories.UtilisateurRepository;

import java.util.List;

/**
 * Couche Service (logique métier) responsable de la gestion du référentiel des matières
 * pédagogiques au sein du microservice {@code service-utilisateurs}.
 *
 * Rôle architectural :
 * 1. Centraliser les règles métier liées au catalogue des unités d'enseignement (fonctionnalité F16) :
 *    contrôle d'unicité des intitulés, vérification d'existence avant consultation, mise à jour
 *    ou suppression.
 * 2. Garantir l'atomicité des opérations sur la table {@code public.matiere} grâce à {@code @Transactional}
 *    (contrainte de qualité CQ5).
 * 3. Publier de manière asynchrone chaque opération d'administration dans Apache Kafka via
 *    {@link AuditEventProducer} pour alimenter le microservice {@code service-tracabilite}
 *    (table {@code historique}, fonctionnalités F13 et F14).
 */
@Service // Déclare cette classe comme un Bean métier géré par le conteneur Spring
@Transactional // Toutes les méthodes publiques s'exécutent dans une transaction SQL (commit si succès, rollback si RuntimeException)
public class MatiereService {

    // Dépendances injectées par constructeur (immuables grâce à "final")
    private final MatiereRepository matiereRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final AuditEventProducer auditEventProducer;

    /**
     * Injection de dépendances par constructeur explicite (recommandée par Spring).
     *
     * @param matiereRepository     Accès aux données de la table {@code public.matiere}
     * @param utilisateurRepository Accès aux données de la table {@code public.utilisateur} (résolution de l'auteur d'audit)
     * @param auditEventProducer    Producteur Kafka chargé d'émettre les traces d'audit
     */
    public MatiereService(MatiereRepository matiereRepository,
                          UtilisateurRepository utilisateurRepository,
                          AuditEventProducer auditEventProducer) {
        this.matiereRepository = matiereRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.auditEventProducer = auditEventProducer;
    }

    /**
     * Crée une nouvelle matière pédagogique après contrôle de l'unicité de son intitulé,
     * puis publie un événement d'audit asynchrone dans Kafka.
     *
     * @param request    Données d'entrée validées de la matière à créer
     * @param keycloakId Identifiant UUID ({@code sub} du jeton JWT) de l'administrateur auteur de l'action
     * @return Le DTO représentant la matière nouvellement enregistrée dans PostgreSQL
     * @throws DuplicateResourceException Si une matière portant cet intitulé existe déjà (HTTP 409)
     */
    public MatiereResponse creerMatiere(MatiereRequest request, String keycloakId) {
        String intitulePropre = request.intitule().trim();

        // Règle métier : empêche la création de deux matières portant le même intitulé
        if (matiereRepository.existsByIntitule(intitulePropre)) {
            throw new DuplicateResourceException("Une matière existe déjà avec l'intitulé : " + intitulePropre);
        }

        Matiere matiere = new Matiere();
        matiere.setIntitule(intitulePropre);
        matiere.setDescription(request.description());

        Matiere sauvegarde = matiereRepository.save(matiere);

        // Publication asynchrone de la trace d'audit vers Apache Kafka (utilisateurId, action, details)
        publierAudit(
                keycloakId,
                "CREATION_MATIERE",
                "Création de la matière [" + sauvegarde.getIntitule() + "] (ID=" + sauvegarde.getId() + ")"
        );

        return MatiereResponse.fromEntity(sauvegarde);
    }

    /**
     * Récupère l'ensemble des matières enregistrées dans le référentiel de l'établissement.
     *
     * {@code @Transactional(readOnly = true)} désactive le Dirty Checking Hibernate pour optimiser
     * les performances de lecture.
     *
     * @return La liste complète des matières converties en {@link MatiereResponse}
     */
    @Transactional(readOnly = true)
    public List<MatiereResponse> listerToutesLesMatieres() {
        return matiereRepository.findAll()
                .stream()
                .map(MatiereResponse::fromEntity)
                .toList();
    }

    /**
     * Recherche une matière spécifique par son identifiant primaire PostgreSQL.
     *
     * @param id Identifiant numérique de la matière recherchée
     * @return Le DTO correspondant à la matière trouvée
     * @throws ResourceNotFoundException Si aucune matière ne correspond à cet ID (HTTP 404)
     */
    @Transactional(readOnly = true)
    public MatiereResponse obtenirMatiereParId(Integer id) {
        Matiere matiere = matiereRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Matière introuvable avec l'ID : " + id));
        return MatiereResponse.fromEntity(matiere);
    }

    /**
     * Met à jour l'intitulé et la description d'une matière existante
     * et publie un événement d'audit asynchrone dans Kafka.
     *
     * @param id         Identifiant primaire de la matière à modifier
     * @param request    Nouvelles données validées
     * @param keycloakId Identifiant UUID Keycloak de l'administrateur auteur de la modification
     * @return Le DTO mis à jour
     * @throws ResourceNotFoundException  Si l'ID n'existe pas (HTTP 404)
     * @throws DuplicateResourceException Si le nouvel intitulé appartient déjà à une autre matière (HTTP 409)
     */
    public MatiereResponse modifierMatiere(Integer id, MatiereRequest request, String keycloakId) {
        // 1. Vérifie que la matière cible existe bien en base
        Matiere matiere = matiereRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Matière introuvable avec l'ID : " + id));

        String nouvelIntitule = request.intitule().trim();

        // 2. Vérifie que le nouvel intitulé n'est pas déjà pris par une AUTRE matière (!existante.getId().equals(id))
        matiereRepository.findByIntitule(nouvelIntitule)
                .filter(existante -> !existante.getId().equals(id))
                .ifPresent(existante -> {
                    throw new DuplicateResourceException("L'intitulé de matière est déjà utilisé : " + nouvelIntitule);
                });

        // 3. Met à jour l'entité et persiste les changements
        matiere.setIntitule(nouvelIntitule);
        matiere.setDescription(request.description());
        Matiere sauvegarde = matiereRepository.save(matiere);

        // 4. Publication asynchrone de la trace d'audit vers Apache Kafka (utilisateurId, action, details)
        publierAudit(
                keycloakId,
                "MODIFICATION_MATIERE",
                "Mise à jour de la matière [" + sauvegarde.getIntitule() + "] (ID=" + id + ")"
        );

        return MatiereResponse.fromEntity(sauvegarde);
    }

    /**
     * Supprime définitivement une matière de la base de données PostgreSQL
     * et publie un événement d'audit asynchrone dans Kafka.
     *
     * @param id         Identifiant de la matière à supprimer
     * @param keycloakId Identifiant UUID Keycloak de l'administrateur auteur de la suppression
     * @throws ResourceNotFoundException Si la matière n'existe pas (HTTP 404)
     */
    public void supprimerMatiere(Integer id, String keycloakId) {
        // Récupération de l'entité pour vérifier son existence (HTTP 404) et conserver son intitulé pour l'audit
        Matiere matiere = matiereRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Matière introuvable avec l'ID : " + id));

        String intituleSupprime = matiere.getIntitule();

        matiereRepository.delete(matiere);

        // Publication asynchrone de la trace d'audit vers Apache Kafka (utilisateurId, action, details)
        publierAudit(
                keycloakId,
                "SUPPRESSION_MATIERE",
                "Suppression définitive de la matière [" + intituleSupprime + "] (ID=" + id + ")"
        );
    }

    /**
     * Méthode utilitaire privée résolvant l'identifiant local PostgreSQL de l'administrateur
     * à partir de son identifiant Keycloak ({@code sub}), puis déléguant l'envoi Kafka
     * à {@link AuditEventProducer}.
     *
     * @param keycloakId Identifiant OIDC de l'utilisateur connecté
     * @param action     Code normalisé de l'opération métier réalisée
     * @param details    Description lisible de l'opération pour les journaux d'administration
     */
    private void publierAudit(String keycloakId, String action, String details) {
        Utilisateur acteur = utilisateurRepository.findByKeycloakId(keycloakId).orElse(null);
        Integer acteurId = (acteur != null) ? acteur.getId() : null;
        String email = (acteur != null) ? acteur.getEmail() : keycloakId;

        auditEventProducer.publierEvenement(
                acteurId,
                action,
                details + " par " + email
        );
    }
}