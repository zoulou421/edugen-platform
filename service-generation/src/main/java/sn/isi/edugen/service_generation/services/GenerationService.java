package sn.isi.edugen.service_generation.services;

import sn.isi.edugen.service_generation.dtos.GenerationRequestDto;
import sn.isi.edugen.service_generation.dtos.GenerationResponseDto;

/**
 * Interface de la couche métier dédiée à la génération pédagogique assistée par IA (RAG).
 *
 * <p>Correspondance avec la conception du mémoire :
 * <ul>
 *     <li><b>F7 :</b> Générer une réponse contextualisée à une question en langage naturel.</li>
 *     <li><b>F8 :</b> Générer un cours personnalisé à partir des extraits du corpus documentaire.</li>
 *     <li><b>CQ3 :</b> Garantir un retour JSON conforme au schéma de la section 3.2.2.5
 *     ou signaler explicitement une insuffisance documentaire.</li>
 * </ul>
 * </p>
 */
public interface GenerationService {

    /**
     * Traite une demande de question en langage naturel (fonctionnalité <b>F7</b>).
     *
     * @param request la demande de l'apprenant (utilisateur, matière optionnelle, question)
     * @return une {@link GenerationResponseDto} au format JSON F7 ({@code statut}, {@code reponse}, {@code sources})
     *         ou {@code statut = "insuffisant"}
     */
    GenerationResponseDto genererReponse(GenerationRequestDto request);

    /**
     * Traite une demande de génération de cours personnalisé (fonctionnalité <b>F8</b>).
     *
     * @param request la demande de l'apprenant (utilisateur, matière, consigne, niveau visé)
     * @return une {@link GenerationResponseDto} au format JSON F8 ({@code statut}, {@code titre}, {@code niveau},
     *         {@code contenu}, {@code sources}) ou {@code statut = "insuffisant"}
     */
    GenerationResponseDto genererCours(GenerationRequestDto request);
}