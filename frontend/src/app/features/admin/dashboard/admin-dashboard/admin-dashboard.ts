import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
}

export interface ContenuGenere {
  id: number;
  titre: string;
  consigne?: string;
  contenu: string;
  niveau?: string;
  typeContenu?: string;
  statut: 'GENERE' | 'VALIDE' | 'REJETE' | 'PUBLIE';
  matiereId?: number;
  matiereNom?: string;
  dateGeneration?: string;
}

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './admin-dashboard.html',
  styleUrls: ['./admin-dashboard.scss']
})
export class AdminDashboard implements OnInit {
  private readonly apiUrl = 'http://localhost:8083/api/contenus';

  coursAValiderOuPublier: ContenuGenere[] = [];
  coursPublies: ContenuGenere[] = [];
  chargement = false;
  message = '';
  erreur = '';

  coursSelectionne: ContenuGenere | null = null;

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.chargerCours();
  }

  chargerCours(): void {
    this.chargement = true;
    this.erreur = '';

    // 1. Cours validés par l'enseignant (en attente de publication)
    this.http
      .get<PageResponse<ContenuGenere>>(`${this.apiUrl}/statut/VALIDE?page=0&size=50`)
      .subscribe({
        next: (res) => {
          this.coursAValiderOuPublier = res.content ?? [];
          this.chargement = false;
        },
        error: (err) => {
          console.error(err);
          this.erreur = 'Impossible de charger les contenus validés.';
          this.chargement = false;
        }
      });

    // 2. Cours déjà publiés dans le catalogue
    this.http
      .get<PageResponse<ContenuGenere>>(`${this.apiUrl}/statut/PUBLIE?page=0&size=50`)
      .subscribe({
        next: (res) => {
          this.coursPublies = res.content ?? [];
        },
        error: (err) => {
          console.error(err);
        }
      });
  }

  examiner(cours: ContenuGenere): void {
    this.coursSelectionne = cours;
  }

  fermerModal(): void {
    this.coursSelectionne = null;
  }

  publierCours(cours: ContenuGenere): void {
    this.message = '';
    this.erreur = '';

    this.http.patch<ContenuGenere>(`${this.apiUrl}/${cours.id}/publier`, {}).subscribe({
      next: () => {
        this.message = `Le cours « ${cours.titre} » est maintenant publié dans le catalogue apprenant.`;
        this.coursSelectionne = null;
        this.chargerCours();
      },
      error: (err) => {
        console.error(err);
        this.erreur = `Échec de la publication du cours « ${cours.titre} ».`;
      }
    });
  }
}
