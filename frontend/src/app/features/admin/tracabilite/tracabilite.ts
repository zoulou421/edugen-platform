import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  HistoriqueService,
  HistoriqueResponse,
} from '../../../core/services/tracabilite/historique.service';

@Component({
  selector: 'app-tracabilite',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './tracabilite.html',
  styleUrl: './tracabilite.scss',
})
export class Tracabilite implements OnInit {
  private readonly historiqueService = inject(HistoriqueService);

  // Données & état
  readonly logs = signal<HistoriqueResponse[]>([]);
  readonly loading = signal<boolean>(true);
  readonly errorMessage = signal<string | null>(null);

  // Pagination (mode "tout")
  readonly modeFiltre = signal<'TOUT' | 'UTILISATEUR' | 'ACTION' | 'PERIODE'>('TOUT');
  readonly page = signal<number>(0);
  readonly size = signal<number>(20);
  readonly totalPages = signal<number>(0);
  readonly totalElements = signal<number>(0);

  // Paramètres des filtres
  filtreUtilisateurId = '';
  filtreAction = '';
  filtreDebut = '';
  filtreFin = '';

  ngOnInit(): void {
    this.chargerTout(0);
  }

  /**
   * GET /api/v1/historique?page={p}&size={s}
   */
  chargerTout(pageIndex = 0): void {
    this.modeFiltre.set('TOUT');
    this.page.set(pageIndex);
    this.loading.set(true);
    this.errorMessage.set(null);

    this.historiqueService.listerTout(pageIndex, this.size()).subscribe({
      next: (res) => {
        this.logs.set(res.content);
        this.totalPages.set(res.totalPages);
        this.totalElements.set(res.totalElements);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(
          err?.error?.message ||
          "Impossible de charger le journal d'audit. Vérifie que passerelle-api et service-tracabilite sont démarrés."
        );
        this.loading.set(false);
      },
    });
  }

  /**
   * GET /api/v1/historique/utilisateur/{id}
   */
  filtrerParUtilisateur(): void {
    const id = Number(this.filtreUtilisateurId);
    if (!id || id <= 0) {
      this.errorMessage.set('Veuillez saisir un ID utilisateur valide.');
      return;
    }

    this.modeFiltre.set('UTILISATEUR');
    this.loading.set(true);
    this.errorMessage.set(null);

    this.historiqueService.rechercherParUtilisateur(id).subscribe({
      next: (data) => {
        this.logs.set(data);
        this.totalElements.set(data.length);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(err?.error?.message || 'Erreur lors de la recherche par utilisateur.');
        this.loading.set(false);
      },
    });
  }

  /**
   * GET /api/v1/historique/action/{action}
   */
  filtrerParAction(): void {
    const action = this.filtreAction.trim().toUpperCase();
    if (!action) {
      this.errorMessage.set("Veuillez saisir un code d'action.");
      return;
    }

    this.modeFiltre.set('ACTION');
    this.loading.set(true);
    this.errorMessage.set(null);

    this.historiqueService.rechercherParAction(action).subscribe({
      next: (data) => {
        this.logs.set(data);
        this.totalElements.set(data.length);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(err?.error?.message || 'Erreur lors de la recherche par action.');
        this.loading.set(false);
      },
    });
  }

  /**
   * GET /api/v1/historique/periode?debut=...&fin=...
   */
  filtrerParPeriode(): void {
    if (!this.filtreDebut || !this.filtreFin) {
      this.errorMessage.set('Veuillez renseigner une date de début et une date de fin.');
      return;
    }

    const debutIso = this.filtreDebut.length === 16 ? `${this.filtreDebut}:00` : this.filtreDebut;
    const finIso = this.filtreFin.length === 16 ? `${this.filtreFin}:59` : this.filtreFin;

    this.modeFiltre.set('PERIODE');
    this.loading.set(true);
    this.errorMessage.set(null);

    this.historiqueService.rechercherParPeriode(debutIso, finIso).subscribe({
      next: (data) => {
        this.logs.set(data);
        this.totalElements.set(data.length);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(err?.error?.message || 'Erreur lors de la recherche par période.');
        this.loading.set(false);
      },
    });
  }

  reinitialiser(): void {
    this.filtreUtilisateurId = '';
    this.filtreAction = '';
    this.filtreDebut = '';
    this.filtreFin = '';
    this.chargerTout(0);
  }

  pagePrecedente(): void {
    if (this.page() > 0) this.chargerTout(this.page() - 1);
  }

  pageSuivante(): void {
    if (this.page() + 1 < this.totalPages()) this.chargerTout(this.page() + 1);
  }

  getActionBadgeClass(action: string): string {
    const a = (action || '').toUpperCase();
    if (a.includes('SUPPRESSION')) return 'badge-action badge-danger';
    if (a.includes('CREATION')) return 'badge-action badge-success';
    if (a.includes('MODIFICATION') || a.includes('AFFECTATION')) return 'badge-action badge-info';
    return 'badge-action';
  }

  formatDate(iso: string): string {
    if (!iso) return '—';
    const d = new Date(iso);
    return isNaN(d.getTime()) ? iso : d.toLocaleString('fr-FR');
  }
}
