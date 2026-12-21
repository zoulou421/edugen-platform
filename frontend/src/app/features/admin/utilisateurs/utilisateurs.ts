import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  UtilisateurService,
  UtilisateurResponse,
  UtilisateurRequest,
} from '../../../core/services/utilisateurs/utilisateur.service';
import {
  MatiereService,
  MatiereResponse,
} from '../../../core/services/utilisateurs/matiere.service';

@Component({
  selector: 'app-utilisateurs',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './utilisateurs.html',
  styleUrl: './utilisateurs.scss',
})
export class Utilisateurs implements OnInit {
  private readonly utilisateurService = inject(UtilisateurService);
  private readonly matiereService = inject(MatiereService);

  // État réactif géré avec les signals Angular
  readonly utilisateurs = signal<UtilisateurResponse[]>([]);
  readonly matieres = signal<MatiereResponse[]>([]);
  readonly loading = signal<boolean>(true);
  readonly errorMessage = signal<string | null>(null);
  readonly searchQuery = signal<string>('');

  // État de la modale Création / Modification
  readonly showUserModal = signal<boolean>(false);
  readonly editingUserId = signal<number | null>(null);
  readonly saving = signal<boolean>(false);
  readonly formError = signal<string | null>(null);

  formUser = {
    nom: '',
    prenom: '',
    email: '',
    role: 'ENSEIGNANT',
    statut: 'ACTIF',
  };

  // État de la modale Affectation de matières
  readonly showMatiereModal = signal<boolean>(false);
  readonly selectedUser = signal<UtilisateurResponse | null>(null);
  selectedMatiereId: number | null = null;
  readonly matiereError = signal<string | null>(null);
  readonly savingMatiere = signal<boolean>(false);

  // Liste filtrée en temps réel selon la recherche (nom, prénom, email ou rôle)
  readonly utilisateursFiltres = computed(() => {
    const q = this.searchQuery().trim().toLowerCase();
    if (!q) return this.utilisateurs();

    return this.utilisateurs().filter(
      (u) =>
        u.nom?.toLowerCase().includes(q) ||
        u.prenom?.toLowerCase().includes(q) ||
        u.email?.toLowerCase().includes(q) ||
        u.roles?.some((r) => r.toLowerCase().includes(q))
    );
  });

  ngOnInit(): void {
    this.chargerUtilisateurs();
    this.chargerMatieres();
  }

  /**
   * Appelle service-utilisateurs via passerelle-api (GET /api/v1/utilisateurs).
   * Le jeton JWT Keycloak est ajouté automatiquement par authInterceptor.
   */
  chargerUtilisateurs(): void {
    this.loading.set(true);
    this.errorMessage.set(null);

    this.utilisateurService.getAll().subscribe({
      next: (data) => {
        this.utilisateurs.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        console.error('Erreur lors du chargement des utilisateurs :', err);
        this.errorMessage.set(
          err?.error?.message ||
          'Impossible de charger les utilisateurs. Vérifie que passerelle-api et service-utilisateurs sont démarrés.'
        );
        this.loading.set(false);
      },
    });
  }

  /**
   * Charge les matières (GET /api/v1/matieres) pour alimenter la liste d'affectation.
   */
  chargerMatieres(): void {
    this.matiereService.getAll().subscribe({
      next: (data) => this.matieres.set(data),
      error: (err) => console.error('Erreur lors du chargement des matières :', err),
    });
  }

  // =========================================================================
  // CRÉATION / MODIFICATION D'UTILISATEUR
  // =========================================================================

  ouvrirCreation(): void {
    this.editingUserId.set(null);
    this.formError.set(null);
    this.formUser = {
      nom: '',
      prenom: '',
      email: '',
      role: 'ENSEIGNANT',
      statut: 'ACTIF',
    };
    this.showUserModal.set(true);
  }

  ouvrirModification(user: UtilisateurResponse): void {
    this.editingUserId.set(user.id);
    this.formError.set(null);
    const premierRole = user.roles?.[0]?.replace(/^ROLE_/, '').toUpperCase() || 'APPRENANT';
    this.formUser = {
      nom: user.nom,
      prenom: user.prenom,
      email: user.email,
      role: premierRole,
      statut: user.statut || 'ACTIF',
    };
    this.showUserModal.set(true);
  }

  fermerUserModal(): void {
    if (this.saving()) return;
    this.showUserModal.set(false);
    this.formError.set(null);
  }

  enregistrerUtilisateur(): void {
    if (!this.formUser.nom.trim() || !this.formUser.prenom.trim() || !this.formUser.email.trim()) {
      this.formError.set('Le nom, le prénom et l’email sont obligatoires.');
      return;
    }

    const payload: UtilisateurRequest = {
      nom: this.formUser.nom.trim(),
      prenom: this.formUser.prenom.trim(),
      email: this.formUser.email.trim(),
      statut: this.formUser.statut,
      roles: [this.formUser.role],
    };

    this.saving.set(true);
    this.formError.set(null);

    const id = this.editingUserId();
    const request$ = id
      ? this.utilisateurService.update(id, payload)
      : this.utilisateurService.create(payload);

    request$.subscribe({
      next: () => {
        this.saving.set(false);
        this.showUserModal.set(false);
        this.chargerUtilisateurs();
      },
      error: (err) => {
        this.saving.set(false);
        const details = err?.error?.details
          ? Object.values(err.error.details).join(' | ')
          : '';
        this.formError.set(
          details || err?.error?.message || "Erreur lors de l'enregistrement de l'utilisateur."
        );
      },
    });
  }

  // =========================================================================
  // SUPPRESSION D'UTILISATEUR
  // =========================================================================

  supprimerUtilisateur(user: UtilisateurResponse): void {
    if (!confirm(`Supprimer l'utilisateur ${user.prenom} ${user.nom} (${user.email}) ?`)) {
      return;
    }

    this.utilisateurService.delete(user.id).subscribe({
      next: () => this.chargerUtilisateurs(),
      error: (err) => {
        alert(err?.error?.message || 'Erreur lors de la suppression.');
      },
    });
  }

  // =========================================================================
  // AFFECTATION DE MATIÈRES
  // =========================================================================

  ouvrirAffectationMatieres(user: UtilisateurResponse): void {
    this.selectedUser.set(user);
    this.selectedMatiereId = null;
    this.matiereError.set(null);
    this.chargerMatieres();
    this.showMatiereModal.set(true);
  }

  fermerMatiereModal(): void {
    if (this.savingMatiere()) return;
    this.showMatiereModal.set(false);
    this.selectedUser.set(null);
    this.matiereError.set(null);
  }

  affecterMatiere(): void {
    const user = this.selectedUser();
    if (!user || !this.selectedMatiereId) {
      this.matiereError.set('Veuillez sélectionner une matière.');
      return;
    }

    this.savingMatiere.set(true);
    this.matiereError.set(null);

    this.utilisateurService.affecterMatiere(user.id, Number(this.selectedMatiereId)).subscribe({
      next: (updatedUser) => {
        this.savingMatiere.set(false);
        this.selectedUser.set(updatedUser);
        this.selectedMatiereId = null;
        this.chargerUtilisateurs();
      },
      error: (err) => {
        this.savingMatiere.set(false);
        this.matiereError.set(
          err?.error?.message || "Erreur lors de l'affectation de la matière."
        );
      },
    });
  }

  /**
   * Retourne la classe CSS du badge selon le rôle Keycloak.
   * Retire le préfixe "ROLE_" si présent (ex: "ROLE_ADMINISTRATEUR" -> "ADMINISTRATEUR").
   */
  getRoleBadgeClass(role: string): string {
    const normalizedRole = role.replace(/^ROLE_/, '').toUpperCase();
    switch (normalizedRole) {
      case 'ADMINISTRATEUR':
        return 'badge-role badge-admin';
      case 'ENSEIGNANT':
        return 'badge-role badge-enseignant';
      case 'APPRENANT':
        return 'badge-role badge-apprenant';
      default:
        return 'badge-role';
    }
  }
}
