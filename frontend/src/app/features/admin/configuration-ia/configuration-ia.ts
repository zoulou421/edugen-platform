import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  GenerationService,
  ConfigurationMoteurIa
} from '../../../core/services/generation/generation.service';

// ============================================================================
// COMPOSANT CONFIGURATION IA (ESPACE ADMINISTRATEUR)
// Conforme au BPMN du mémoire (Phase 1 - Préparation de l'environnement) :
//   P4 : Configurer le moteur IA (GET / PUT /api/v1/generation/configuration)
// ============================================================================

@Component({
  selector: 'app-configuration-ia',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './configuration-ia.html',
  styleUrl: './configuration-ia.scss'
})
export class ConfigurationIa implements OnInit {
  private readonly generationService = inject(GenerationService);
  private readonly cdr = inject(ChangeDetectorRef);

  /** Configuration active retournée par service-generation */
  config: ConfigurationMoteurIa | null = null;
  /** Copie éditable liée au formulaire */
  configForm: Partial<ConfigurationMoteurIa> = {};

  loading = false;
  saving = false;
  error: string | null = null;
  success: string | null = null;

  ngOnInit(): void {
    this.loadConfiguration();
  }

  /**
   * Charge la configuration active depuis GET /api/v1/generation/configuration.
   */
  loadConfiguration(): void {
    this.loading = true;
    this.error = null;
    this.success = null;

    this.generationService.getConfiguration().subscribe({
      next: (res) => {
        this.config = res;
        this.configForm = { ...res };
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.config = null;
        this.error =
          err?.error?.message ||
          'Impossible de récupérer la configuration de service-generation (port 8085 via 8080).';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  /**
   * Sauvegarde les modifications via PUT /api/v1/generation/configuration.
   */
  saveConfiguration(): void {
    this.saving = true;
    this.error = null;
    this.success = null;

    this.generationService.updateConfiguration(this.configForm).subscribe({
      next: (res) => {
        this.config = res;
        this.configForm = { ...res };
        this.success = 'Configuration du moteur IA mise à jour avec succès.';
        this.saving = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.error =
          err?.error?.message || 'Erreur lors de la mise à jour de la configuration.';
        this.saving = false;
        this.cdr.detectChanges();
      }
    });
  }
}
