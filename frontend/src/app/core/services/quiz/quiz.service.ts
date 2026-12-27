import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface ReponseOptionDto {
  texte: string;
  estCorrecte: boolean;
}

export interface QuestionDto {
  ordre: number;
  type: string;
  enonce: string;
  reponses: ReponseOptionDto[];
}

export interface QuizGenerationRequest {
  matiereId: number;
  theme: string;
  type: string;
  niveau: string;
  nbQuestions: number;
}

export interface QuizResponse {
  statut: string;
  message: string | null;
  titre: string | null;
  type: string;
  questions: QuestionDto[];
  sources: number[];
}

export interface ReponseSoumiseDto {
  ordre: number;
  texteSelectionne: string;
}

export interface CorrectionRequest {
  quizId: number;
  reponses: ReponseSoumiseDto[];
  questionsRef: QuestionDto[];
}

export interface DetailCorrectionDto {
  ordre: number;
  enonce: string;
  reponseApprenant: string;
  bonneReponse: string;
  estCorrecte: boolean;
}

export interface CorrectionResponse {
  quizId: number;
  score: number;
  noteMax: number;
  details: DetailCorrectionDto[];
}

@Injectable({
  providedIn: 'root'
})
export class QuizService {
  // Passe par l'API Gateway (port 8080)
  private readonly apiUrl = 'http://localhost:8080/api/v1/quiz';

  constructor(private http: HttpClient) {}

  genererQuiz(request: QuizGenerationRequest): Observable<QuizResponse> {
    return this.http.post<QuizResponse>(`${this.apiUrl}/generer`, request);
  }

  corrigerQuiz(request: CorrectionRequest): Observable<CorrectionResponse> {
    return this.http.post<CorrectionResponse>(`${this.apiUrl}/corriger`, request);
  }
}
