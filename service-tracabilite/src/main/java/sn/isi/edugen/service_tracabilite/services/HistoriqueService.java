package sn.isi.edugen.service_tracabilite.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.isi.edugen.service_tracabilite.dtos.EvenementAuditDTO;
import sn.isi.edugen.service_tracabilite.dtos.HistoriqueResponseDTO;
import sn.isi.edugen.service_tracabilite.entities.Historique;
import sn.isi.edugen.service_tracabilite.repositories.HistoriqueRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Couche métier (Service) gérant l'enregistrement et la consultation des traces d'audit
 * de la plateforme EduGen (fonctionnalités F13 et F14 du mémoire).
 *
 * Rôle architectural :
 * 1. Centraliser les règles métier de normalisation des événements d'audit reçus depuis Kafka.
 * 2. Assurer l'intégrité transactionnelle des écritures dans PostgreSQL (contrainte CQ5 / RNF6).
 * 3. Fournir des méthodes de consultation filtrées pour le tableau de bord administrateur.
 */
@Service // Déclare cette classe comme un Bean de service métier dans le conteneur IoC de Spring
@Transactional(readOnly = true) // Optimise par défaut toutes les méthodes de lecture en mode lecture seule
public class HistoriqueService {

    // Logger SLF4J permettant de tracer l'activité du service dans la console et les journaux Docker
    private static final Logger log = LoggerFactory.getLogger(HistoriqueService.class);

    // Dépendance vers la couche d'accès aux données (immuable grâce à "final")
    private final HistoriqueRepository historiqueRepository;

    /**
     * Constructeur avec injection explicite des dépendances (sans Lombok).
     * Spring injecte automatiquement l'implémentation générée de {@link HistoriqueRepository}.
     *
     * @param historiqueRepository Repository JPA d'accès à la table "public.historique"
     */
    public HistoriqueService(HistoriqueRepository historiqueRepository) {
        this.historiqueRepository = historiqueRepository;
    }

    /**
     * Transforme un événement reçu depuis Apache Kafka en entité {@link Historique}
     * et le persiste de façon transactionnelle dans PostgreSQL.
     *
     * @param evenement Contrat d'événement désérialisé depuis le topic "evenements.audit"
     * @return Le DTO représentant l'enregistrement sauvegardé avec son ID généré
     */
    @Transactional // Surcharge readOnly=true : ouvre une transaction en écriture (COMMIT ou ROLLBACK automatique)
    public HistoriqueResponseDTO enregistrerEvenement(EvenementAuditDTO evenement) {
        // 1. Normalisation du code d'action en majuscules sans espaces superflus
        String actionNormalisee = (evenement.action() != null && !evenement.action().isBlank())
                ? evenement.action().trim().toUpperCase()
                : "ACTION_NON_SPECIFIEE";

        // 2. Enrichissement de la colonne "details" avec le nom du microservice émetteur
        //    (la table PostgreSQL "historique" ne possédant pas de colonne dédiée "service_source")
        String detailsFormates = formaterDetailsAvecSource(evenement.serviceSource(), evenement.details());

        // 3. Récupération de l'horodatage d'origine ou fallback sur l'heure courante du serveur
        LocalDateTime horodatage = (evenement.dateHeure() != null) ? evenement.dateHeure() : LocalDateTime.now();

        // 4. Construction de l'entité JPA prête pour l'insertion
        Historique entite = new Historique(
                evenement.utilisateurId(),
                actionNormalisee,
                horodatage,
                detailsFormates
        );

        // 5. Persistance effective en base de données PostgreSQL
        Historique sauvegarde = historiqueRepository.save(entite);

        // 6. Journalisation applicative confirmant le succès de l'écriture
        log.info("Trace d'audit enregistrée [ID={}, Action={}, UtilisateurID={}]",
                sauvegarde.getId(), sauvegarde.getAction(), sauvegarde.getUtilisateurId());

        // 7. Conversion et retour du DTO de réponse
        return HistoriqueResponseDTO.fromEntity(sauvegarde);
    }

    /**
     * Retourne l'ensemble des traces d'audit sous forme paginée.
     *
     * @param pageable Paramètres de pagination (numéro de page, taille)
     * @return Page de {@link HistoriqueResponseDTO} triée de la trace la plus récente à la plus ancienne
     */
    public Page<HistoriqueResponseDTO> listerTout(Pageable pageable) {
        return historiqueRepository.findAllByOrderByDateHeureDesc(pageable)
                // Transforme chaque entité Historique de la page en HistoriqueResponseDTO
                .map(HistoriqueResponseDTO::fromEntity);
    }

    /**
     * Recherche l'historique complet des opérations associées à un utilisateur spécifique.
     *
     * @param utilisateurId Identifiant primaire de l'utilisateur
     * @return Liste des traces d'audit correspondantes
     */
    public List<HistoriqueResponseDTO> rechercherParUtilisateur(Integer utilisateurId) {
        return historiqueRepository.findByUtilisateurIdOrderByDateHeureDesc(utilisateurId)
                .stream()
                .map(HistoriqueResponseDTO::fromEntity)
                .toList();
    }

    /**
     * Recherche toutes les traces d'audit correspondant à un code d'action donné.
     *
     * @param action Code de l'action (ex : "CREATION_UTILISATEUR", "AFFECTATION_MATIERE")
     * @return Liste des traces correspondantes
     */
    public List<HistoriqueResponseDTO> rechercherParAction(String action) {
        return historiqueRepository.findByActionIgnoreCaseOrderByDateHeureDesc(action)
                .stream()
                .map(HistoriqueResponseDTO::fromEntity)
                .toList();
    }

    /**
     * Recherche toutes les traces d'audit enregistrées dans un intervalle de temps donné.
     *
     * @param debut Date/heure de début de la recherche
     * @param fin   Date/heure de fin de la recherche
     * @return Liste des traces comprises entre {@code debut} et {@code fin}
     */
    public List<HistoriqueResponseDTO> rechercherParPeriode(LocalDateTime debut, LocalDateTime fin) {
        return historiqueRepository.findByDateHeureBetweenOrderByDateHeureDesc(debut, fin)
                .stream()
                .map(HistoriqueResponseDTO::fromEntity)
                .toList();
    }

    /**
     * Méthode utilitaire privée préfixant la description de l'événement par le nom du microservice
     * source entre crochets (ex : "[service-utilisateurs] Création du compte...").
     *
     * @param serviceSource Nom technique du microservice émetteur
     * @param details       Texte descriptif brut de l'événement
     * @return Texte formaté prêt à être stocké dans la colonne "details"
     */
    private String formaterDetailsAvecSource(String serviceSource, String details) {
        String contenu = (details != null) ? details : "";
        if (serviceSource != null && !serviceSource.isBlank()) {
            return "[" + serviceSource.trim() + "] " + contenu;
        }
        return contenu;
    }
}