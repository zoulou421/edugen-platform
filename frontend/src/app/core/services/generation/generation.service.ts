import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

// ============================================================================
// INTERFACES DE CONTRAT (ALIGNÉES SUR service-generation Java / Spring Boot)
// ============================================================================

/**
 * Configuration active du moteur d'IA (ConfigurationMoteurIaDto.java).
 * Accessible via GET et modifiable via PUT /api/v1/generation/configuration.
 */
export interface ConfigurationMoteurIa {
  id: number;                 // Identifiant unique de la configuration en base
  utilisateurId: number;      // ID de l'administrateur ayant fait la dernière mise à jour
  modeleLlm: string;          // Modèle de langage Ollama (ex: "llama3.2")
  modeleEmbedding: string;    // Modèle de vectorisation
  tailleFragment: number;     // Longueur d'un fragment en caractères (min: 50)
  chevauchement: number;      // Chevauchement entre deux fragments (min: 0)
  nbResultats: number;        // Nombre max de fragments retournés (top_k, min: 1)
  seuilSimilarite: number;    // Seuil minimal de similarité cosinus (0.0 à 1.0)
  nbTentatives: number;       // Nombre max de relances si le JSON du LLM est non conforme (min: 1)
  dateMiseAJour?: string;     // Horodatage ISO de la dernière mise à jour
}

/**
 * Corps de la requête JSON attendu par GenerationController.java
 * pour POST /api/v1/generation/reponse et POST /api/v1/generation/cours
 * (GenerationRequestDto.java).
 */
export interface GenerationRequest {
  utilisateurId: number;      // Obligatoire (@NotNull)
  matiereId?: number | null;  // Obligatoire pour un cours, optionnel pour une question
  consigne: string;           // Obligatoire (@NotBlank) — utilisé pour la question ET le cours
  niveau?: string | null;     // Niveau académique (ex: "Licence 3"), utilisé pour un cours
}

/**
 * Réponse structurée conforme à GenerationResponseDto.java (@JsonInclude NON_NULL).
 */
export interface GenerationResponse {
  statut: 'ok' | 'insuffisant'; // "insuffisant" si le corpus ne couvre pas le sujet
  titre?: string | null;        // Présent pour un cours (statut === 'ok')
  niveau?: string | null;       // Présent pour un cours (statut === 'ok')
  contenu?: string | null;      // Présent pour un cours (statut === 'ok')
  reponse?: string | null;      // Présent pour une question (statut === 'ok')
  sources?: number[];           // Numéros des fragments sources cités (traçabilité CQ4)
  message?: string | null;      // Explication si statut === 'insuffisant'
}

// ============================================================================
// SERVICE ANGULAR D'ACCÈS À service-generation VIA LA PASSERELLE API
// ============================================================================

@Injectable({
  providedIn: 'root'
})
export class GenerationService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/v1/generation';

  /**
   * GET http://localhost:8080/api/v1/generation/configuration
   */
  getConfiguration(): Observable<ConfigurationMoteurIa> {
    return this.http.get<ConfigurationMoteurIa>(`${this.baseUrl}/configuration`);
  }

  /**
   * PUT http://localhost:8080/api/v1/generation/configuration
   */
  updateConfiguration(config: Partial<ConfigurationMoteurIa>): Observable<ConfigurationMoteurIa> {
    return this.http.put<ConfigurationMoteurIa>(`${this.baseUrl}/configuration`, config);
  }

  /**
   * POST http://localhost:8080/api/v1/generation/reponse
   */
  genererReponse(payload: GenerationRequest): Observable<GenerationResponse> {
    return this.http.post<GenerationResponse>(`${this.baseUrl}/reponse`, payload);
  }

  /**
   * POST http://localhost:8080/api/v1/generation/cours
   */
  genererCours(payload: GenerationRequest): Observable<GenerationResponse> {
    return this.http.post<GenerationResponse>(`${this.baseUrl}/cours`, payload);
  }
}
