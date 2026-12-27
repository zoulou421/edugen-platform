import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { QuizService, QuizGenerationRequest } from '../../../../core/services/quiz/quiz.service';

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
}

export interface ContenuGenere {
  id: number;
  titre: string;
  consigne?: string;
  typeContenu?: string;
  statut: string;
  matiereId?: number;
  matiereNom?: string;
}

export interface ReponseOption {
  id?: number;
  texte: string;
  estCorrecte: boolean;
}

export interface QuestionQuiz {
  id?: number;
  ordre: number;
  type?: string;
  enonce: string;
  reponses: ReponseOption[];
}

export interface QuizDetail {
  id: number;
  titre: string;
  consigne?: string;
  niveau?: string;
  matiereId?: number;
  matiereNom?: string;
  questions: QuestionQuiz[];
}

export interface DetailCorrection {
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
  details: DetailCorrection[];
}

@Component({
  selector: 'app-quiz-apprenant',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './quiz-apprenant.html',
  styleUrls: ['./quiz-apprenant.scss']
})
export class QuizApprenant implements OnInit {
  private readonly gatewayUrl = 'http://localhost:8080';

  quizPublies: ContenuGenere[] = [];
  quizActif: QuizDetail | null = null;
  reponsesSelectionnees: Record<number, string> = {};
  correction: CorrectionResponse | null = null;

  // Formulaire de génération IA
  genForm: QuizGenerationRequest = {
    matiereId: 3,
    theme: '',
    type: 'QUIZ',
    niveau: 'Licence 3',
    nbQuestions: 3
  };

  chargementListe = false;
  chargementQuiz = false;
  generationEnCours = false;
  soumissionEnCours = false;
  erreur = '';
  sauvegardeMessage = '';

  constructor(
    private http: HttpClient,
    private quizService: QuizService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.chargerQuizPublies();
  }

  genererEtDemarrerQuiz(): void {
    if (!this.genForm.theme.trim()) {
      this.erreur = 'Veuillez saisir un thème pour générer le quiz.';
      return;
    }

    this.generationEnCours = true;
    this.erreur = '';
    this.correction = null;
    this.sauvegardeMessage = '';
    this.reponsesSelectionnees = {};

    this.quizService.genererQuiz(this.genForm).subscribe({
      next: (res) => {
        this.generationEnCours = false;

        if (res.statut !== 'ok' || !res.questions || res.questions.length === 0) {
          this.erreur =
            res.message ||
            'Les ressources disponibles ne permettent pas de générer un quiz sur ce thème.';
          this.cdr.detectChanges();
          return;
        }

        const questionsTriees = [...res.questions].sort(
          (a, b) => (a.ordre ?? 0) - (b.ordre ?? 0)
        );

        this.quizActif = {
          id: 1, // ID temporaire tant que la persistance n'est pas branchée
          titre: res.titre || this.genForm.theme,
          niveau: this.genForm.niveau,
          matiereId: this.genForm.matiereId,
          questions: questionsTriees
        };

        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Erreur génération quiz :', err);
        this.erreur = `Impossible de générer le quiz (${err.status || 'réseau'}).`;
        this.generationEnCours = false;
        this.cdr.detectChanges();
      }
    });
  }

  chargerQuizPublies(): void {
    this.chargementListe = true;
    this.erreur = '';

    this.http
      .get<PageResponse<ContenuGenere>>(
        `${this.gatewayUrl}/api/contenus/statut/PUBLIE?page=0&size=50`
      )
      .subscribe({
        next: (res) => {
          const items = res.content ?? [];
          this.quizPublies = items.filter(
            (c) => !c.typeContenu || c.typeContenu.toUpperCase() === 'QUIZ'
          );
          this.chargementListe = false;
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Erreur chargement des quiz :', err);
          this.erreur = `Impossible de charger les quiz (${err.status || 'réseau'}).`;
          this.chargementListe = false;
          this.cdr.detectChanges();
        }
      });
  }

  demarrerQuiz(item: ContenuGenere): void {
    this.chargementQuiz = true;
    this.erreur = '';
    this.correction = null;
    this.sauvegardeMessage = '';
    this.reponsesSelectionnees = {};

    this.http.get<QuizDetail>(`${this.gatewayUrl}/api/quiz/${item.id}`).subscribe({
      next: (quiz) => {
        const questionsTriees = [...(quiz.questions ?? [])].sort(
          (a, b) => (a.ordre ?? 0) - (b.ordre ?? 0)
        );
        this.quizActif = {
          ...quiz,
          titre: quiz.titre || item.titre,
          matiereId: quiz.matiereId ?? item.matiereId,
          matiereNom: quiz.matiereNom ?? item.matiereNom,
          questions: questionsTriees
        };
        this.chargementQuiz = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error(`Erreur chargement quiz #${item.id} :`, err);
        this.erreur = `Ce contenu n'est pas un quiz valide ou est indisponible (${err.status || 'réseau'}).`;
        this.chargementQuiz = false;
        this.cdr.detectChanges();
      }
    });
  }

  selectionnerReponse(ordre: number, texte: string): void {
    if (this.correction) return;
    this.reponsesSelectionnees[ordre] = texte;
  }

  toutesQuestionsRepondues(): boolean {
    if (!this.quizActif || this.quizActif.questions.length === 0) return false;
    return this.quizActif.questions.every(
      (q) => !!this.reponsesSelectionnees[q.ordre]
    );
  }

  soumettreQuiz(): void {
    if (!this.quizActif) return;

    this.soumissionEnCours = true;
    this.erreur = '';

    const payload = {
      quizId: this.quizActif.id,
      reponses: this.quizActif.questions.map((q) => ({
        ordre: q.ordre,
        texteSelectionne: this.reponsesSelectionnees[q.ordre] ?? ''
      })),
      questionsRef: this.quizActif.questions.map((q) => ({
        ordre: q.ordre,
        type: q.type || 'QCM',
        enonce: q.enonce,
        reponses: (q.reponses ?? []).map((r) => ({
          texte: r.texte,
          estCorrecte: !!r.estCorrecte
        }))
      }))
    };

    this.quizService.corrigerQuiz(payload).subscribe({
      next: (res) => {
        this.correction = res;
        this.soumissionEnCours = false;
        this.enregistrerResultat(res);
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Erreur correction quiz :', err);
        this.erreur = `Erreur lors de la correction (${err.status || 'réseau'}).`;
        this.soumissionEnCours = false;
        this.cdr.detectChanges();
      }
    });
  }

  private enregistrerResultat(correction: CorrectionResponse): void {
    const resultatPayload = {
      quizId: correction.quizId,
      score: correction.score,
      noteMax: correction.noteMax
    };

    this.http
      .post(`${this.gatewayUrl}/api/resultats`, resultatPayload)
      .subscribe({
        next: () => {
          this.sauvegardeMessage = 'Résultat enregistré dans votre historique.';
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.warn('Résultat non sauvegardé automatiquement :', err);
        }
      });
  }

  retourCatalogue(): void {
    this.quizActif = null;
    this.correction = null;
    this.reponsesSelectionnees = {};
    this.erreur = '';
    this.sauvegardeMessage = '';
  }

  pourcentageScore(): number {
    if (!this.correction || this.correction.noteMax <= 0) return 0;
    return Math.round((this.correction.score / this.correction.noteMax) * 100);
  }
}
