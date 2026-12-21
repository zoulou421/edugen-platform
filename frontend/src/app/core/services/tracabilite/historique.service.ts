import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';

/**
 * Miroir exact du record Java HistoriqueResponseDTO.java.
 * Renvoyé par service-tracabilite via passerelle-api.
 */
export interface HistoriqueResponse {
  id: number;
  utilisateurId: number | null;
  action: string;
  dateHeure: string; // Format ISO-8601 (ex: "2026-12-16T13:30:00.123456")
  details: string;
}

/**
 * Miroir générique de org.springframework.data.domain.Page<T> (Spring Data).
 */
export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number; // Index de la page courante (0-indexed)
  first: boolean;
  last: boolean;
  empty: boolean;
}

/**
 * Service Angular communiquant avec HistoriqueController via passerelle-api.
 * URL cible : http://localhost:8080/api/v1/historique
 * Le jeton JWT Keycloak (rôle ADMINISTRATEUR) est injecté par authInterceptor.
 */
@Injectable({
  providedIn: 'root',
})
export class HistoriqueService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/v1/historique`;

  /**
   * GET /api/v1/historique?page=0&size=20
   * Liste tout l'historique d'audit de manière paginée.
   */
  listerTout(page = 0, size = 20): Observable<PageResponse<HistoriqueResponse>> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    return this.http.get<PageResponse<HistoriqueResponse>>(this.apiUrl, { params });
  }

  /**
   * GET /api/v1/historique/utilisateur/{utilisateurId}
   * Recherche toutes les traces liées à un utilisateur.
   */
  rechercherParUtilisateur(utilisateurId: number): Observable<HistoriqueResponse[]> {
    return this.http.get<HistoriqueResponse[]>(
      `${this.apiUrl}/utilisateur/${utilisateurId}`
    );
  }

  /**
   * GET /api/v1/historique/action/{action}
   * Filtre les traces selon le code normalisé de l'action.
   */
  rechercherParAction(action: string): Observable<HistoriqueResponse[]> {
    return this.http.get<HistoriqueResponse[]>(
      `${this.apiUrl}/action/${encodeURIComponent(action)}`
    );
  }

  /**
   * GET /api/v1/historique/periode?debut=...&fin=...
   * Recherche les traces entre deux horodatages ISO-8601.
   */
  rechercherParPeriode(debut: string, fin: string): Observable<HistoriqueResponse[]> {
    const params = new HttpParams()
      .set('debut', debut)
      .set('fin', fin);

    return this.http.get<HistoriqueResponse[]>(`${this.apiUrl}/periode`, { params });
  }
}
