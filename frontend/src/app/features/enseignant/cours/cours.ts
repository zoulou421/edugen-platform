import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  PedagogiqueService,
  ContenuGenereResponse,
  CoursDetailResponse
} from '../../../core/services/pedagogique/pedagogique.service';
import {
  MatiereService,
  MatiereResponse
} from '../../../core/services/utilisateurs/matiere.service';
import {
  UtilisateurService,
  UtilisateurResponse
} from '../../../core/services/utilisateurs/utilisateur.service';

@Component({
  selector: 'app-cours',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './cours.html',
  styleUrl: './cours.scss'
})
export class Cours implements OnInit {
  private readonly pedagogiqueService = inject(PedagogiqueService);
  private readonly matiereService = inject(MatiereService);
  private readonly utilisateurService = inject(UtilisateurService);
  private readonly cdr = inject(ChangeDetectorRef);

  enseignantConnecte: UtilisateurResponse | null = null;
  matieres: MatiereResponse[] = [];
  contenus: ContenuGenereResponse[] = [];

  /** Filtres d'affichage */
  selectedMatiereId: number | null = null;
  selectedStatut: 'GENERE' | 'VALIDE' | 'REJETE' | 'PUBLIE' | 'TOUS' = 'GENERE';

  /** Aperçu et décision sur un cours */
  coursSelectionne: CoursDetailResponse | null = null;
  commentaireRejet = '';
  loading = false;
  loadingDetail = false;
  submitting = false;
  errorMessage: string | null = null;
  successMessage: string | null = null;

  ngOnInit(): void {
    this.chargerDonnees();
  }

  chargerDonnees(): void {
    this.loading = true;
    this.errorMessage = null;

    this.utilisateurService.getProfilCourant().subscribe({
      next: (profil) => {
        this.enseignantConnecte = profil;
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Impossible de récupérer votre profil enseignant.';
        this.cdr.detectChanges();
      }
    });

    this.matiereService.getAll().subscribe({
      next: (data) => {
        this.matieres = data;
        this.cdr.detectChanges();
      }
    });

    this.chargerContenus();
  }

  chargerContenus(): void {
    this.loading = true;
    this.errorMessage = null;
    const statut = this.selectedStatut === 'TOUS' ? undefined : this.selectedStatut;

    this.pedagogiqueService.getContenus(statut).subscribe({
      next: (data) => {
        this.contenus = data.filter((c) => c.typeContenu === 'COURS');
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage =
          err?.error?.message || 'Impossible de charger les cours à valider.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  get contenusFiltres(): ContenuGenereResponse[] {
    if (!this.selectedMatiereId) {
      return this.contenus;
    }
    return this.contenus.filter((c) => c.matiereId === this.selectedMatiereId);
  }

  getNomMatiere(matiereId: number): string {
    return this.matieres.find((m) => m.id === matiereId)?.intitule || `Matière #${matiereId}`;
  }

  ouvrirCours(contenu: ContenuGenereResponse): void {
    this.loadingDetail = true;
    this.coursSelectionne = null;
    this.commentaireRejet = '';
    this.errorMessage = null;
    this.successMessage = null;

    this.pedagogiqueService.getCoursById(contenu.id).subscribe({
      next: (detail) => {
        this.coursSelectionne = detail;
        this.loadingDetail = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Impossible de charger le détail de ce cours.';
        this.loadingDetail = false;
        this.cdr.detectChanges();
      }
    });
  }

  fermerDetail(): void {
    this.coursSelectionne = null;
    this.commentaireRejet = '';
  }

  envoyerDecision(decision: 'VALIDE' | 'REJETE'): void {
    if (!this.coursSelectionne || !this.enseignantConnecte) return;

    if (decision === 'REJETE' && !this.commentaireRejet.trim()) {
      this.errorMessage = 'Veuillez indiquer un motif de rejet pédagogique.';
      return;
    }

    this.submitting = true;
    this.errorMessage = null;
    this.successMessage = null;

    this.pedagogiqueService
      .validerContenu({
        contenuId: this.coursSelectionne.id,
        utilisateurId: this.enseignantConnecte.id,
        decision,
        commentaire: this.commentaireRejet.trim() || undefined
      })
      .subscribe({
        next: () => {
          this.successMessage =
            decision === 'VALIDE'
              ? 'Cours validé avec succès ! Il est désormais disponible pour publication (P13).'
              : 'Cours rejeté avec le commentaire pédagogique.';
          this.coursSelectionne = null;
          this.commentaireRejet = '';
          this.submitting = false;
          this.chargerContenus();
          this.cdr.detectChanges();
        },
        error: (err) => {
          this.errorMessage =
            err?.error?.message || "Erreur lors de l'enregistrement de la décision.";
          this.submitting = false;
          this.cdr.detectChanges();
        }
      });
  }
}
