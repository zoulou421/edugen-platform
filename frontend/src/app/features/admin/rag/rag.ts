import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  RagService,
  RagHealthResponse,
  SearchResponse,
  IndexResponse
} from '../../../core/services/rag/rag.service';
import {
  MatiereService,
  MatiereResponse
} from '../../../core/services/utilisateurs/matiere.service';
import {
  UtilisateurService,
  UtilisateurResponse
} from '../../../core/services/utilisateurs/utilisateur.service';

// ============================================================================
// COMPOSANT RAG (ESPACE ADMINISTRATEUR — ACTIVITÉS P2 / P3)
// Permet de :
//   1. Vérifier l'état de santé et la configuration active de service-rag
//   2. Effectuer une recherche sémantique vectorielle (pgvector + cache Redis)
//   3. Indexer un nouveau texte brut ou un fichier PDF dans la base vectorielle
//      en le rattachant à une matière et à un enseignant source
// ============================================================================

@Component({
  selector: 'app-rag',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './rag.html',
  styleUrl: './rag.scss'
})
export class Rag implements OnInit {
  // Injection moderne des services Angular
  private readonly ragService = inject(RagService);
  private readonly matiereService = inject(MatiereService);
  private readonly utilisateurService = inject(UtilisateurService);
  // Indispensable en mode zoneless (Angular 22) pour rafraîchir la vue après un appel HTTP
  private readonly cdr = inject(ChangeDetectorRef);

  // ==========================================================================
  // ÉTAT GLOBAL & NAVIGATION PAR ONGLETS
  // ==========================================================================

  /** Onglet actuellement actif dans l'interface ('search' ou 'index') */
  activeTab: 'search' | 'index' = 'search';

  // ==========================================================================
  // RÉFÉRENTIELS MATIÈRES & ENSEIGNANTS (TRAÇABILITÉ P5 -> P2/P3 -> P12)
  // ==========================================================================

  /** Liste des matières retournées par GET /api/v1/matieres */
  matieres: MatiereResponse[] = [];
  /** Liste des utilisateurs ayant le rôle ENSEIGNANT */
  enseignants: UtilisateurResponse[] = [];
  /** Matière sélectionnée pour rattacher le document RAG */
  selectedMatiereId: number | null = null;
  /** Enseignant source sélectionné pour rattacher le document RAG */
  selectedEnseignantId: number | null = null;

  // ==========================================================================
  // ÉTAT DE SANTÉ & CONFIGURATION ACTIVE (GET /health)
  // ==========================================================================

  /** Données de santé retournées par le microservice FastAPI service-rag */
  health: RagHealthResponse | null = null;
  /** Indique si la vérification de santé est en cours */
  healthLoading = false;
  /** Message d'erreur éventuel si service-rag ou la passerelle est inaccessible */
  healthError: string | null = null;

  // ==========================================================================
  // RECHERCHE SÉMANTIQUE (POST /search)
  // ==========================================================================

  /** Requête ou question saisie en langage naturel */
  searchQuery = '';
  /** Nombre maximal de fragments à retourner (optionnel : surcharge la config DB) */
  searchTopK: number | null = 5;
  /** Seuil minimal de similarité cosinus entre 0 et 1 (optionnel) */
  searchThreshold: number | null = 0.35;
  /** Identifiant d'une ressource précise pour filtrer la recherche (optionnel) */
  searchRessourceId: number | null = null;

  /** Résultat complet retourné par la recherche vectorielle */
  searchResult: SearchResponse | null = null;
  /** Indicateur de chargement pendant l'appel à POST /search */
  searching = false;
  /** Message d'erreur affiché en cas d'échec de la recherche */
  searchError: string | null = null;

  // ==========================================================================
  // INDEXATION DE CONTENU (POST /index & POST /index/pdf)
  // ==========================================================================

  /** Mode d'indexation sélectionné ('text' pour texte brut, 'pdf' pour fichier) */
  indexMode: 'text' | 'pdf' = 'text';
  /** Identifiant logique de la ressource pédagogique dans PostgreSQL */
  indexRessourceId: number | null = null;
  /** Titre lisible de la ressource pédagogique */
  indexTitre = '';
  /** Contenu texte brut à découper et vectoriser (utilisé si indexMode === 'text') */
  indexContenu = '';
  /** Fichier PDF sélectionné par l'utilisateur (utilisé si indexMode === 'pdf') */
  selectedFile: File | null = null;

  /** Résultat retourné après une indexation réussie */
  indexResult: IndexResponse | null = null;
  /** Indicateur de chargement pendant l'envoi et la vectorisation */
  indexing = false;
  /** Message d'erreur affiché si l'indexation échoue */
  indexError: string | null = null;

  // ==========================================================================
  // CYCLE DE VIE ANGULAR
  // ==========================================================================

  /**
   * Au chargement du composant :
   * - on interroge GET /health pour afficher l'état du service RAG
   * - on charge les matières et les enseignants depuis service-utilisateurs
   */
  ngOnInit(): void {
    this.checkHealth();
    this.loadReferentiels();
  }

  // ==========================================================================
  // MÉTHODES DE CHARGEMENT DES RÉFÉRENTIELS
  // ==========================================================================

  /**
   * Charge les matières (MatiereResponse[]) et les enseignants (UtilisateurResponse[])
   * via les services existants de service-utilisateurs.
   */
  loadReferentiels(): void {
    this.matiereService.getAll().subscribe({
      next: (data) => {
        this.matieres = data;
        this.cdr.detectChanges();
      },
      error: () => {
        this.indexError = 'Impossible de charger la liste des matières.';
        this.cdr.detectChanges();
      }
    });

    this.utilisateurService.getAll().subscribe({
      next: (users) => {
        this.enseignants = users.filter((u) => u.roles?.includes('ENSEIGNANT'));
        this.cdr.detectChanges();
      },
      error: () => {
        this.indexError = 'Impossible de charger la liste des enseignants.';
        this.cdr.detectChanges();
      }
    });
  }

  // ==========================================================================
  // MÉTHODES D'INTERACTION AVEC service-rag
  // ==========================================================================

  /**
   * Vérifie la disponibilité de service-rag et récupère ses paramètres actifs
   * (modèle d'embeddings, taille de fragment, chevauchement, top_k, seuil).
   */
  checkHealth(): void {
    this.healthLoading = true;
    this.healthError = null;

    this.ragService.getHealth().subscribe({
      next: (res) => {
        this.health = res;
        this.searchTopK = res.nb_resultats;
        this.searchThreshold = res.seuil_similarite;
        this.healthLoading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.health = null;
        this.healthError =
          err?.error?.detail ||
          'Impossible de joindre service-rag via la passerelle API (port 8080).';
        this.healthLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  /**
   * Bascule entre l'onglet de recherche sémantique et l'onglet d'indexation.
   */
  setTab(tab: 'search' | 'index'): void {
    this.activeTab = tab;
  }

  /**
   * Lance une recherche sémantique vectorielle sur le corpus indexé dans pgvector.
   */
  onSearch(): void {
    const query = this.searchQuery.trim();
    if (!query) {
      this.searchError = 'Veuillez saisir une question ou un mot-clé.';
      return;
    }

    this.searching = true;
    this.searchError = null;
    this.searchResult = null;

    this.ragService
      .search({
        query,
        top_k: this.searchTopK,
        threshold: this.searchThreshold,
        ressource_id: this.searchRessourceId
      })
      .subscribe({
        next: (res) => {
          this.searchResult = res;
          this.searching = false;
          this.cdr.detectChanges();
        },
        error: (err) => {
          this.searchError =
            err?.error?.detail || 'Erreur lors de la recherche vectorielle.';
          this.searching = false;
          this.cdr.detectChanges();
        }
      });
  }

  /**
   * Capture le fichier PDF sélectionné via le champ <input type="file">.
   */
  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.selectedFile = input.files[0];
    } else {
      this.selectedFile = null;
    }
  }

  /**
   * Soumet le formulaire d'indexation (texte brut ou fichier PDF)
   * avec rattachement à la matière et à l'enseignant source.
   */
  onIndexSubmit(): void {
    if (!this.selectedMatiereId || !this.selectedEnseignantId) {
      this.indexError =
        'Veuillez sélectionner une matière et un enseignant source.';
      return;
    }

    if (!this.indexRessourceId || !this.indexTitre.trim()) {
      this.indexError = "Veuillez renseigner l'ID de la ressource et son titre.";
      return;
    }

    this.indexing = true;
    this.indexError = null;
    this.indexResult = null;

    if (this.indexMode === 'text') {
      if (!this.indexContenu.trim()) {
        this.indexError = 'Veuillez saisir le contenu texte à indexer.';
        this.indexing = false;
        return;
      }

      this.ragService
        .indexText({
          ressource_id: this.indexRessourceId,
          titre: this.indexTitre.trim(),
          contenu: this.indexContenu.trim(),
          matiere_id: Number(this.selectedMatiereId),
          enseignant_id: Number(this.selectedEnseignantId)
        })
        .subscribe({
          next: (res) => {
            this.indexResult = res;
            this.indexing = false;
            this.cdr.detectChanges();
          },
          error: (err) => {
            this.indexError =
              err?.error?.detail || "Erreur lors de l'indexation du texte.";
            this.indexing = false;
            this.cdr.detectChanges();
          }
        });
    } else {
      if (!this.selectedFile) {
        this.indexError = 'Veuillez sélectionner un fichier PDF.';
        this.indexing = false;
        return;
      }

      this.ragService
        .indexPdf(
          this.indexRessourceId,
          this.indexTitre.trim(),
          this.selectedFile,
          Number(this.selectedMatiereId),
          Number(this.selectedEnseignantId)
        )
        .subscribe({
          next: (res) => {
            this.indexResult = res;
            this.indexing = false;
            this.cdr.detectChanges();
          },
          error: (err) => {
            this.indexError =
              err?.error?.detail || "Erreur lors de l'indexation du PDF.";
            this.indexing = false;
            this.cdr.detectChanges();
          }
        });
    }
  }

  /**
   * Convertit un score de similarité cosinus (0 à 1) en pourcentage lisible.
   * Exemple : 0.6164 -> "61.6 %"
   */
  formatSimilarity(score: number): string {
    return `${(score * 100).toFixed(1)} %`;
  }
}
