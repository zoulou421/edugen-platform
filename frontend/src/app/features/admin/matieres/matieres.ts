import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  MatiereService,
  MatiereResponse,
  MatiereRequest,
} from '../../../core/services/utilisateurs/matiere.service';

@Component({
  selector: 'app-matieres',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './matieres.html',
  styleUrl: './matieres.scss',
})
export class Matieres implements OnInit {
  private readonly matiereService = inject(MatiereService);

  // État réactif géré avec les signals Angular
  readonly matieres = signal<MatiereResponse[]>([]);
  readonly loading = signal<boolean>(true);
  readonly errorMessage = signal<string | null>(null);
  readonly searchQuery = signal<string>('');

  // État de la modale Création / Modification
  readonly showModal = signal<boolean>(false);
  readonly editingId = signal<number | null>(null);
  readonly saving = signal<boolean>(false);
  readonly formError = signal<string | null>(null);

  form: MatiereRequest = {
    intitule: '',
    description: '',
  };

  // Liste filtrée en temps réel (intitulé ou description)
  readonly matieresFiltrees = computed(() => {
    const q = this.searchQuery().trim().toLowerCase();
    if (!q) return this.matieres();

    return this.matieres().filter(
      (m) =>
        m.intitule?.toLowerCase().includes(q) ||
        m.description?.toLowerCase().includes(q)
    );
  });

  ngOnInit(): void {
    this.chargerMatieres();
  }

  /**
   * GET /api/v1/matieres
   */
  chargerMatieres(): void {
    this.loading.set(true);
    this.errorMessage.set(null);

    this.matiereService.getAll().subscribe({
      next: (data) => {
        this.matieres.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        console.error('Erreur lors du chargement des matières :', err);
        this.errorMessage.set(
          err?.error?.message ||
          'Impossible de charger les matières. Vérifie que passerelle-api et service-utilisateurs sont démarrés.'
        );
        this.loading.set(false);
      },
    });
  }

  // =========================================================================
  // CRÉATION / MODIFICATION
  // =========================================================================

  ouvrirCreation(): void {
    this.editingId.set(null);
    this.form = { intitule: '', description: '' };
    this.formError.set(null);
    this.showModal.set(true);
  }

  ouvrirModification(matiere: MatiereResponse): void {
    this.editingId.set(matiere.id);
    this.form = {
      intitule: matiere.intitule,
      description: matiere.description || '',
    };
    this.formError.set(null);
    this.showModal.set(true);
  }

  fermerModal(): void {
    if (this.saving()) return;
    this.showModal.set(false);
    this.formError.set(null);
  }

  enregistrer(): void {
    const intitule = this.form.intitule.trim();
    if (!intitule) {
      this.formError.set("L'intitulé de la matière est obligatoire.");
      return;
    }
    if (intitule.length > 150) {
      this.formError.set("L'intitulé ne doit pas dépasser 150 caractères.");
      return;
    }

    const payload: MatiereRequest = {
      intitule,
      description: this.form.description?.trim() || undefined,
    };

    this.saving.set(true);
    this.formError.set(null);

    const id = this.editingId();
    const request$ = id
      ? this.matiereService.update(id, payload)
      : this.matiereService.create(payload);

    request$.subscribe({
      next: () => {
        this.saving.set(false);
        this.showModal.set(false);
        this.chargerMatieres();
      },
      error: (err) => {
        this.saving.set(false);
        const details = err?.error?.details
          ? Object.values(err.error.details).join(' | ')
          : '';
        this.formError.set(
          details || err?.error?.message || "Erreur lors de l'enregistrement de la matière."
        );
      },
    });
  }

  // =========================================================================
  // SUPPRESSION
  // =========================================================================

  supprimer(matiere: MatiereResponse): void {
    if (!confirm(`Supprimer la matière "${matiere.intitule}" ?`)) {
      return;
    }

    this.matiereService.delete(matiere.id).subscribe({
      next: () => this.chargerMatieres(),
      error: (err) => {
        alert(err?.error?.message || 'Erreur lors de la suppression.');
      },
    });
  }
}
