import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';

/**
 * Miroir exact du record Java MatiereResponse.java.
 * Attention : le champ s'appelle "intitule" (et non "nom").
 */
export interface MatiereResponse {
  id: number;
  intitule: string;
  description?: string | null;
}

/**
 * Miroir exact du record Java MatiereRequest.java.
 * Utilisé pour la création (POST) et la mise à jour (PUT) d'une matière.
 */
export interface MatiereRequest {
  intitule: string;      // Obligatoire, max 150 caractères
  description?: string;  // Facultatif
}

/**
 * Service Angular communiquant avec service-utilisateurs via passerelle-api.
 * URL cible : http://localhost:8080/api/v1/matieres
 * Le jeton JWT Keycloak est injecté automatiquement par authInterceptor.
 */
@Injectable({
  providedIn: 'root',
})
export class MatiereService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/v1/matieres`;

  /**
   * GET /api/v1/matieres
   * Récupère la liste de toutes les matières pédagogiques.
   */
  getAll(): Observable<MatiereResponse[]> {
    return this.http.get<MatiereResponse[]>(this.apiUrl);
  }

  /**
   * GET /api/v1/matieres/{id}
   * Récupère une matière par son identifiant.
   */
  getById(id: number): Observable<MatiereResponse> {
    return this.http.get<MatiereResponse>(`${this.apiUrl}/${id}`);
  }

  /**
   * POST /api/v1/matieres
   * Crée une nouvelle matière (réservé ADMINISTRATEUR).
   */
  create(payload: MatiereRequest): Observable<MatiereResponse> {
    return this.http.post<MatiereResponse>(this.apiUrl, payload);
  }

  /**
   * PUT /api/v1/matieres/{id}
   * Met à jour une matière existante (réservé ADMINISTRATEUR).
   */
  update(id: number, payload: MatiereRequest): Observable<MatiereResponse> {
    return this.http.put<MatiereResponse>(`${this.apiUrl}/${id}`, payload);
  }

  /**
   * DELETE /api/v1/matieres/{id}
   * Supprime une matière par son identifiant (réservé ADMINISTRATEUR).
   */
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
