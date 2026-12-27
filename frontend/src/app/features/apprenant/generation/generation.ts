import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  GenerationService,
  GenerationResponse
} from '../../../core/services/generation/generation.service';
import {
  MatiereService,
  MatiereResponse
} from '../../../core/services/utilisateurs/matiere.service';
import {
  UtilisateurService,
  UtilisateurResponse
} from '../../../core/services/utilisateurs/utilisateur.service';

// ============================================================================
// COMPOSANT GÉNÉRATION IA (ESPACE APPRENANT)
// Conforme au BPMN du mémoire (Phase 2 - Exploitation) :
//   1. P9 : Demander un contenu personnalisé / cours structuré (POST /cours)
//   2. P6 : Poser une question en langage naturel (POST /reponse)
// Note : La configuration du moteur IA (P4) est réservée à l'Administrateur.
// ============================================================================

@Component({
  selector: 'app-generation',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './generation.html',
  styleUrl: './generation.scss'
})
export class Generation implements OnInit {
  private readonly generationService = inject(GenerationService);
  private readonly matiereService = inject(MatiereService);
  private readonly utilisateurService = inject(UtilisateurService);
  // Indispensable en mode zoneless (Angular 22) pour rafraîchir le DOM après un subscribe()
  private readonly cdr = inject(ChangeDetectorRef);

  // ==========================================================================
  // RÉFÉRENTIELS CHARGÉS AUTOMATIQUEMENT (PROFIL CONNECTÉ & MATIÈRES)
  // ==========================================================================

  /** Profil de l'apprenant actuellement connecté (GET /api/v1/utilisateurs/me) */
  apprenantConnecte: UtilisateurResponse | null = null;
  /** Liste des matières disponibles (GET /api/v1/matieres) */
  matieres: MatiereResponse[] = [];
  /** Message d'erreur si le chargement des référentiels échoue */
  referentielsError: string | null = null;

  // ==========================================================================
  // NAVIGATION PAR ONGLETS
  // ==========================================================================

  /** Onglet actuellement actif : 'cours' (P9) ou 'reponse' (P6) */
  activeTab: 'cours' | 'reponse' = 'cours';

  // ==========================================================================
  // P9 : GÉNÉRATION DE COURS STRUCTURÉ (POST /cours)
  // ==========================================================================

  /** Matière sélectionnée ciblant le corpus RAG */
  coursMatiereId: number | null = null;
  /** Niveau académique visé pour adapter la pédagogie du cours */
  coursNiveau = 'Licence 3';
  /** Sujet ou consigne pédagogique (@NotBlank private String consigne) */
  coursConsigne = '';

  /** Résultat JSON retourné par POST /api/v1/generation/cours */
  coursResult: GenerationResponse | null = null;
  /** Indicateur de chargement pendant la génération Ollama + RAG */
  generatingCours = false;
  /** Message d'erreur éventuel */
  coursError: string | null = null;

  // ==========================================================================
  // P6 : RÉPONSE EN LANGAGE NATUREL (POST /reponse)
  // ==========================================================================

  /** Matière optionnelle pour filtrer la recherche RAG */
  reponseMatiereId: number | null = null;
  /** Question saisie par l'apprenant (envoyée dans le champ JSON 'consigne') */
  reponseQuestion = '';

  /** Résultat JSON retourné par POST /api/v1/generation/reponse */
  reponseResult: GenerationResponse | null = null;
  /** Indicateur de chargement pendant la synthèse Ollama + RAG */
  generatingReponse = false;
  /** Message d'erreur éventuel */
  reponseError: string | null = null;

  // ==========================================================================
  // CYCLE DE VIE ANGULAR
  // ==========================================================================

  ngOnInit(): void {
    this.loadReferentiels();
  }

  /**
   * Charge automatiquement le profil de l'apprenant connecté et la liste des matières.
   */
  loadReferentiels(): void {
    this.referentielsError = null;

    this.utilisateurService.getProfilCourant().subscribe({
      next: (profil) => {
        this.apprenantConnecte = profil;
        this.cdr.detectChanges();
      },
      error: () => {
        this.referentielsError =
          'Impossible de récupérer votre profil utilisateur connecté.';
        this.cdr.detectChanges();
      }
    });

    this.matiereService.getAll().subscribe({
      next: (data) => {
        this.matieres = data;
        this.cdr.detectChanges();
      },
      error: () => {
        this.referentielsError =
          'Impossible de charger la liste des matières.';
        this.cdr.detectChanges();
      }
    });
  }

  // ==========================================================================
  // MÉTHODES DE NAVIGATION
  // ==========================================================================

  setTab(tab: 'cours' | 'reponse'): void {
    this.activeTab = tab;
  }

  // ==========================================================================
  // MÉTHODES P9 : GÉNÉRATION DE COURS
  // ==========================================================================

  onGenerateCours(): void {
    if (!this.apprenantConnecte) {
      this.coursError = 'Profil apprenant non chargé. Veuillez réessayer.';
      return;
    }

    if (!this.coursMatiereId) {
      this.coursError = 'Veuillez sélectionner une matière.';
      return;
    }

    const consigne = this.coursConsigne.trim();
    if (!consigne) {
      this.coursError = 'Veuillez saisir le sujet ou la consigne du cours.';
      return;
    }

    this.generatingCours = true;
    this.coursError = null;
    this.coursResult = null;

    this.generationService
      .genererCours({
        utilisateurId: this.apprenantConnecte.id,
        matiereId: Number(this.coursMatiereId),
        niveau: this.coursNiveau,
        consigne
      })
      .subscribe({
        next: (res) => {
          this.coursResult = res;
          this.generatingCours = false;
          this.cdr.detectChanges();
        },
        error: (err) => {
          this.coursError =
            err?.error?.message || 'Erreur lors de la génération du cours.';
          this.generatingCours = false;
          this.cdr.detectChanges();
        }
      });
  }

  // ==========================================================================
  // MÉTHODES P6 : RÉPONSE EN LANGAGE NATUREL
  // ==========================================================================

  onGenerateReponse(): void {
    if (!this.apprenantConnecte) {
      this.reponseError = 'Profil apprenant non chargé. Veuillez réessayer.';
      return;
    }

    const consigne = this.reponseQuestion.trim();
    if (!consigne) {
      this.reponseError = 'Veuillez saisir une question.';
      return;
    }

    this.generatingReponse = true;
    this.reponseError = null;
    this.reponseResult = null;

    this.generationService
      .genererReponse({
        utilisateurId: this.apprenantConnecte.id,
        matiereId: this.reponseMatiereId ? Number(this.reponseMatiereId) : null,
        consigne
      })
      .subscribe({
        next: (res) => {
          this.reponseResult = res;
          this.generatingReponse = false;
          this.cdr.detectChanges();
        },
        error: (err) => {
          this.reponseError =
            err?.error?.message || 'Erreur lors de la génération de la réponse.';
          this.generatingReponse = false;
          this.cdr.detectChanges();
        }
      });
  }
}
