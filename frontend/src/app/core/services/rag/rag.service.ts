import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

// ============================================================================
// INTERFACES DE CONTRAT (ALIGNÉES SUR LE BACKEND FASTAPI service-rag)
// ============================================================================

/**
 * Réponse de l'endpoint GET /health de service-rag.
 */
export interface RagHealthResponse {
  status: string;
  service: string;
  embedding_model_active: string;
  embedding_model_db: string;
  dimension: number;
  taille_fragment: number;
  chevauchement: number;
  nb_resultats: number;
  seuil_similarite: number;
}

/**
 * Corps de la requête JSON pour indexer un texte brut (POST /index).
 */
export interface IndexTextRequest {
  ressource_id: number;          // Identifiant logique de la ressource pédagogique
  titre: string;                 // Titre lisible du document
  contenu: string;               // Texte complet à découper et vectoriser
  matiere_id?: number | null;    // ID de la matière associée (P5)
  enseignant_id?: number | null; // ID de l'enseignant source (pour validation P12)
}

/**
 * Réponse retournée après l'indexation d'un texte ou d'un PDF.
 */
export interface IndexResponse {
  ressource_id: number;
  titre: string;
  chunks_indexed: number;
  taille_fragment: number;
  chevauchement: number;
}

/**
 * Corps de la requête JSON pour une recherche sémantique (POST /search).
 */
export interface SearchRequest {
  query: string;
  top_k?: number | null;
  threshold?: number | null;
  ressource_id?: number | null;
  matiere_id?: number | null;    // Optionnel : filtrer par matière
  enseignant_id?: number | null; // Optionnel : filtrer par enseignant
}

/**
 * Représente un fragment de document retourné par la recherche vectorielle pgvector.
 */
export interface RagFragment {
  id: number;
  ressource_id: number;
  titre: string;
  position: number;
  contenu: string;
  similarity: number;
  matiere_id?: number | null;
  enseignant_id?: number | null;
}

/**
 * Réponse complète de l'endpoint POST /search.
 */
export interface SearchResponse {
  statut: 'ok' | 'insuffisant';
  source: 'cache' | 'pgvector';
  top_k: number;
  threshold: number;
  results: RagFragment[];
}

// ============================================================================
// SERVICE ANGULAR D'ACCÈS À service-rag VIA LA PASSERELLE API
// ============================================================================

@Injectable({
  providedIn: 'root'
})
export class RagService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/rag';

  getHealth(): Observable<RagHealthResponse> {
    return this.http.get<RagHealthResponse>(`${this.baseUrl}/health`);
  }

  indexText(payload: IndexTextRequest): Observable<IndexResponse> {
    return this.http.post<IndexResponse>(`${this.baseUrl}/index`, payload);
  }

  indexPdf(
    ressourceId: number,
    titre: string,
    file: File,
    matiereId?: number | null,
    enseignantId?: number | null
  ): Observable<IndexResponse> {
    const formData = new FormData();
    formData.append('ressource_id', String(ressourceId));
    formData.append('titre', titre);
    formData.append('file', file);

    if (matiereId !== undefined && matiereId !== null) {
      formData.append('matiere_id', String(matiereId));
    }
    if (enseignantId !== undefined && enseignantId !== null) {
      formData.append('enseignant_id', String(enseignantId));
    }

    return this.http.post<IndexResponse>(`${this.baseUrl}/index/pdf`, formData);
  }

  search(payload: SearchRequest): Observable<SearchResponse> {
    return this.http.post<SearchResponse>(`${this.baseUrl}/search`, payload);
  }
}
