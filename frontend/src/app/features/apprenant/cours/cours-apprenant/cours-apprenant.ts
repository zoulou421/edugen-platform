import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
}

export interface ContenuGenere {
  id: number;
  titre: string;
  consigne?: string;
  contenu?: string;
  niveau?: string;
  typeContenu?: string;
  statut: string;
  matiereId?: number;
  matiereNom?: string;
}

@Component({
  selector: 'app-cours-apprenant',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './cours-apprenant.html',
  styleUrls: ['./cours-apprenant.scss']
})
export class CoursApprenant implements OnInit {
  private readonly apiUrl = 'http://localhost:8083/api/contenus';
  private readonly coursApiUrl = 'http://localhost:8083/api/cours';

  coursPublies: ContenuGenere[] = [];
  coursSelectionne: ContenuGenere | null = null;
  chargement = false;
  chargementDetail = false;
  erreur = '';

  constructor(
    private http: HttpClient,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.chargerCatalogue();
  }

  chargerCatalogue(): void {
    this.chargement = true;
    this.erreur = '';

    this.http
      .get<PageResponse<ContenuGenere>>(`${this.apiUrl}/statut/PUBLIE?page=0&size=50`)
      .subscribe({
        next: (res) => {
          this.coursPublies = res.content ?? [];
          this.chargement = false;
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Erreur chargement catalogue :', err);
          this.erreur = `Erreur lors du chargement (${err.status || 'réseau'}).`;
          this.chargement = false;
          this.cdr.detectChanges();
        }
      });
  }

  consulter(cours: ContenuGenere): void {
    this.coursSelectionne = cours;

    if (!cours.contenu) {
      this.chargementDetail = true;
      this.http.get<ContenuGenere>(`${this.coursApiUrl}/${cours.id}`).subscribe({
        next: (detail) => {
          this.coursSelectionne = { ...cours, ...detail };
          this.chargementDetail = false;
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Erreur chargement du cours :', err);
          this.chargementDetail = false;
          this.cdr.detectChanges();
        }
      });
    }
  }

  fermer(): void {
    this.coursSelectionne = null;
  }

  private nomFichier(titre: string, extension: string): string {
    const propre = titre
      .toLowerCase()
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/^-|-$/g, '');
    return `${propre || 'cours'}.${extension}`;
  }

  telechargerTxt(cours: ContenuGenere): void {
    const corps = cours.contenu || 'Aucun contenu texte disponible.';
    const texte = [
      cours.titre.toUpperCase(),
      '='.repeat(cours.titre.length),
      '',
      cours.consigne ? `Consigne : ${cours.consigne}` : '',
      cours.matiereNom ? `Matière : ${cours.matiereNom}` : `Matière #${cours.matiereId ?? ''}`,
      '',
      '----------------------------------------',
      '',
      corps
    ]
      .filter((ligne) => ligne !== '')
      .join('\n');

    const blob = new Blob([texte], { type: 'text/plain;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = this.nomFichier(cours.titre, 'txt');
    a.click();
    URL.revokeObjectURL(url);
  }

  telechargerPdf(cours: ContenuGenere): void {
    const fenetre = window.open('', '_blank', 'width=850,height=700');
    if (!fenetre) return;

    const corps = cours.contenu || 'Aucun contenu texte disponible.';
    const contenuHtml = corps.replace(/</g, '&lt;').replace(/>/g, '&gt;');
    fenetre.document.write(`
      <!DOCTYPE html>
      <html lang="fr">
      <head>
        <meta charset="UTF-8" />
        <title>${cours.titre}</title>
        <style>
          body { font-family: Arial, sans-serif; padding: 40px; color: #1e293b; line-height: 1.6; }
          h1 { color: #312e81; border-bottom: 2px solid #e2e8f0; padding-bottom: 10px; }
          .meta { color: #64748b; font-size: 14px; margin-bottom: 24px; font-style: italic; }
          .contenu { white-space: pre-line; font-size: 14px; }
        </style>
      </head>
      <body>
        <h1>${cours.titre}</h1>
        <div class="meta">
          ${cours.matiereNom || 'Matière #' + (cours.matiereId ?? '')}
          ${cours.consigne ? ' — « ' + cours.consigne + ' »' : ''}
        </div>
        <div class="contenu">${contenuHtml}</div>
      </body>
      </html>
    `);
    fenetre.document.close();
    fenetre.focus();
    fenetre.print();
  }
}
