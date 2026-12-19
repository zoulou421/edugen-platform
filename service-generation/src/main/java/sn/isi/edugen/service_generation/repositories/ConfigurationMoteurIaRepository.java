package sn.isi.edugen.service_generation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.isi.edugen.service_generation.entities.ConfigurationMoteurIa;

import java.util.Optional;

/**
 * Interface d'accès aux données (couche Repository) pour l'entité {@link ConfigurationMoteurIa}.
 *
 * <p>Correspondance avec la conception du mémoire :
 * <ul>
 *     <li><b>Table PostgreSQL :</b> {@code configuration_moteur_ia} (Figure 10 &amp; Tableau 26).</li>
 *     <li><b>Fonctionnalité couverte :</b> F15 (Configurer le moteur d'intelligence artificielle).</li>
 *     <li><b>Rôle dans le pipeline RAG (section 3.2.2.5) :</b> Permet à {@code service-generation}
 *     de récupérer dynamiquement la configuration active avant chaque appel au modèle de langage
 *     (F7 : réponses/explications, F8 : cours personnalisés) et à l'administrateur de sauvegarder
 *     une nouvelle configuration.</li>
 * </ul>
 * </p>
 *
 * <p>En étendant {@link JpaRepository}, Spring Data JPA génère automatiquement à l'exécution
 * toutes les opérations CRUD de base ({@code save}, {@code findById}, {@code findAll},
 * {@code deleteById}, etc.) sans qu'il soit nécessaire d'écrire une classe d'implémentation.</p>
 */
@Repository
public interface ConfigurationMoteurIaRepository extends JpaRepository<ConfigurationMoteurIa, Integer> {

    /**
     * Récupère la configuration du moteur d'IA la plus récente.
     *
     * <p>Le tri est effectué d'abord par {@code dateMiseAJour} décroissante, puis par {@code id}
     * décroissant afin de départager de façon déterministe deux enregistrements créés à la même
     * milliseconde.</p>
     *
     * <p>Cette méthode est appelée systématiquement avant chaque génération (F7, F8) pour lire
     * les paramètres actifs du Tableau 27.1 :
     * <ul>
     *     <li>{@code modeleLlm} : modèle de langage interrogé ;</li>
     *     <li>{@code modeleEmbedding} : modèle de vectorisation utilisé par {@code service-rag} ;</li>
     *     <li>{@code tailleFragment} et {@code chevauchement} : stratégie de découpage ;</li>
     *     <li>{@code nbResultats} (k) et {@code seuilSimilarite} : critères de recherche cosinus ;</li>
     *     <li>{@code nbTentatives} : nombre de relances en cas de JSON non conforme (CQ3).</li>
     * </ul>
     * </p>
     *
     * @return un {@link Optional} contenant la configuration active la plus récente,
     *         ou {@link Optional#empty()} si la table {@code configuration_moteur_ia} est vide.
     */
    Optional<ConfigurationMoteurIa> findTopByOrderByDateMiseAJourDescIdDesc();
}