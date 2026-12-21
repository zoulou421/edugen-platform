import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';

/**
 * Miroir exact du record Java UtilisateurResponseDTO.java.
 * Utilisé pour typer les réponses JSON renvoyées par service-utilisateurs.
 */
export interface UtilisateurResponse {
  id: number;
  keycloakId: string;
  nom: string;
  prenom: string;
  email: string;
  statut: string;        // Ex : "ACTIF", "SUSPENDU", "INACTIF"
  dateCreation: string;  // Format ISO-8601 (AAAA-MM-JJ)
  roles: string[];       // Ex : ["ADMINISTRATEUR"], ["ENSEIGNANT"], ["APPRENANT"]
  matieres: string[];    // Ex : ["INF-301 - Architecture Microservices"]
}

/**
 * Miroir exact du record Java UtilisateurRequestDTO.java.
 * Utilisé pour la création (POST) et la mise à jour (PUT) d'un utilisateur.
 */
export interface UtilisateurRequest {
  keycloakId?: string;   // Facultatif lors d'une pré-création manuelle
  nom: string;
  prenom: string;
  email: string;
  statut?: string;       // Facultatif : défaut "ACTIF" côté backend
  roles?: string[];      // Ex : ["ENSEIGNANT"]
}

/**
 * Miroir exact du record Java ErrorResponseDTO.java.
 * Utile pour exploiter proprement les erreurs HTTP 400/404/409/500 côté Angular.
 */
export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  details?: Record<string, string>;
}

/**
 * Service Angular communiquant avec service-utilisateurs via passerelle-api.
 * URL cible : http://localhost:8080/api/v1/utilisateurs
 * Le jeton JWT Keycloak est injecté automatiquement par authInterceptor.
 */
@Injectable({
  providedIn: 'root',
})
export class UtilisateurService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/v1/utilisateurs`;

  /**
   * GET /api/v1/utilisateurs/me
   * Synchronise (Just-In-Time Provisioning) et retourne le profil connecté.
   */
  getProfilCourant(): Observable<UtilisateurResponse> {
    return this.http.get<UtilisateurResponse>(`${this.apiUrl}/me`);
  }

  /**
   * GET /api/v1/utilisateurs
   * Récupère la liste complète des utilisateurs (réservé ADMINISTRATEUR).
   */
  getAll(): Observable<UtilisateurResponse[]> {
    return this.http.get<UtilisateurResponse[]>(this.apiUrl);
  }

  /**
   * GET /api/v1/utilisateurs/{id}
   * Récupère un utilisateur par son identifiant interne PostgreSQL.
   */
  getById(id: number): Observable<UtilisateurResponse> {
    return this.http.get<UtilisateurResponse>(`${this.apiUrl}/${id}`);
  }

  /**
   * POST /api/v1/utilisateurs
   * Crée un nouvel utilisateur (réservé ADMINISTRATEUR).
   */
  create(payload: UtilisateurRequest): Observable<UtilisateurResponse> {
    return this.http.post<UtilisateurResponse>(this.apiUrl, payload);
  }

  /**
   * PUT /api/v1/utilisateurs/{id}
   * Met à jour un utilisateur existant (réservé ADMINISTRATEUR).
   */
  update(id: number, payload: UtilisateurRequest): Observable<UtilisateurResponse> {
    return this.http.put<UtilisateurResponse>(`${this.apiUrl}/${id}`, payload);
  }

  /**
   * DELETE /api/v1/utilisateurs/{id}
   * Supprime un utilisateur par son identifiant (réservé ADMINISTRATEUR).
   */
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  /**
   * POST /api/v1/utilisateurs/{id}/matieres/{matiereId}
   * Affecte une matière existante à un utilisateur (enseignant).
   */
  affecterMatiere(utilisateurId: number, matiereId: number): Observable<UtilisateurResponse> {
    return this.http.post<UtilisateurResponse>(
      `${this.apiUrl}/${utilisateurId}/matieres/${matiereId}`,
      {}
    );
  }

  /**
   * DELETE /api/v1/utilisateurs/{id}/matieres/{matiereId}
   * Retire l'affectation d'une matière à un utilisateur.
   */
  retirerMatiere(utilisateurId: number, matiereId: number): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/${utilisateurId}/matieres/${matiereId}`
    );
  }
}
