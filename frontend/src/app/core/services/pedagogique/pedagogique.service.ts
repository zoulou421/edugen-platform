import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';

// ============================================================================
// INTERFACES ALIGNÉES SUR LES DTOs JAVA DE service-pedagogique
// ============================================================================

export interface SpringPage<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

export interface ContenuGenereResponse {
  id: number;
  typeContenu: 'COURS' | 'QUIZ';
  matiereId: number;
  utilisateurId: number;
  titre: string;
  consigne?: string | null;
  dateGeneration: string;
  statut: 'GENERE' | 'VALIDE' | 'REJETE' | 'PUBLIE';
  datePublication?: string | null;
}

export interface CoursDetailResponse {
  id: number;
  matiereId: number;
  utilisateurId: number;
  titre: string;
  consigne?: string | null;
  contenu: string;
  niveau?: string | null;
  statut: 'GENERE' | 'VALIDE' | 'REJETE' | 'PUBLIE';
  dateGeneration: string;
  datePublication?: string | null;
}

export interface ValidationRequest {
  contenuId: number;
  utilisateurId: number;
  decision: 'VALIDE' | 'REJETE';
  commentaire?: string;
}

export interface ValidationResponse {
  id: number;
  contenuId: number;
  utilisateurId: number;
  decision: 'VALIDE' | 'REJETE';
  commentaire?: string | null;
  dateValidation: string;
}

// ============================================================================
// SERVICE ANGULAR D'ACCÈS À service-pedagogique VIA LA PASSERELLE API
// Routes passerelle-api : /api/contenus/**, /api/cours/**, /api/questions/**,
//                         /api/quiz/**, /api/reponses/**,
//                         /api/reponses-apprenant/**, /api/ressources/**,
//                         /api/resultats/**, /api/validations/**
// ============================================================================

@Injectable({
  providedIn: 'root'
})
export class PedagogiqueService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = environment.apiUrl; // http://localhost:8080/api

  /**
   * Liste les contenus générés par statut (ex: 'GENERE').
   * Extrait `.content` depuis le Page<ContenuGenereResponseDTO> retourné par Spring Data.
   */
  getContenus(
    statut: string = 'GENERE',
    page = 0,
    size = 50
  ): Observable<ContenuGenereResponse[]> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size);

    return this.http
      .get<SpringPage<ContenuGenereResponse>>(
        `${this.baseUrl}/contenus/statut/${statut}`,
        { params }
      )
      .pipe(map((res) => res.content));
  }

  /**
   * Liste les contenus d'une matière filtrés par statut.
   * Retourne directement une List<ContenuGenereResponseDTO>.
   */
  getContenusByMatiereEtStatut(
    matiereId: number,
    statut: string
  ): Observable<ContenuGenereResponse[]> {
    return this.http.get<ContenuGenereResponse[]>(
      `${this.baseUrl}/contenus/matiere/${matiereId}/statut/${statut}`
    );
  }

  /** Récupère le détail complet d'un cours (avec son contenu structuré) */
  getCoursById(id: number): Observable<CoursDetailResponse> {
    return this.http.get<CoursDetailResponse>(`${this.baseUrl}/cours/${id}`);
  }

  /** Envoie la décision pédagogique de l'enseignant (F10 / P12) */
  validerContenu(payload: ValidationRequest): Observable<ValidationResponse> {
    return this.http.post<ValidationResponse>(
      `${this.baseUrl}/validations`,
      payload
    );
  }

  /** Récupère l'historique des validations d'un contenu */
  getValidationsByContenu(contenuId: number): Observable<ValidationResponse[]> {
    return this.http.get<ValidationResponse[]>(
      `${this.baseUrl}/validations/contenu/${contenuId}`
    );
  }

  /** Publie officiellement un contenu validé (F17 / P13) */
  publierContenu(id: number): Observable<ContenuGenereResponse> {
    return this.http.patch<ContenuGenereResponse>(
      `${this.baseUrl}/contenus/${id}/publier`,
      {}
    );
  }
}
