import { Routes } from '@angular/router';
import { authGuard, roleGuard } from './core/auth/auth.guard';

/**
 * Configuration complète des routes de l'application EduGen.
 * - authGuard : vérifie que l'utilisateur est authentifié via Keycloak (sinon redirection login).
 * - roleGuard : vérifie que l'utilisateur possède l'un des rôles autorisés
 *   (ADMINISTRATEUR, ENSEIGNANT, APPRENANT).
 */
export const routes: Routes = [
  // ===========================================================================
  // 1. ROUTE PUBLIQUE / ACCUEIL
  // ===========================================================================
  {
    path: '',
    loadComponent: () =>
      import('./features/home/home').then((m) => m.Home),
    title: 'EduGen — Accueil',
  },

  // ===========================================================================
  // 2. ESPACE ADMINISTRATEUR (rôle : ADMINISTRATEUR)
  // Microservices : service-utilisateurs, service-tracabilite
  // ===========================================================================
  {
    path: 'admin',
    canActivate: [authGuard, roleGuard(['ADMINISTRATEUR'])],
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full',
      },
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./features/admin/dashboard/admin-dashboard/admin-dashboard').then(
            (m) => m.AdminDashboard
          ),
        title: 'Administration — Tableau de bord',
      },
      {
        path: 'utilisateurs',
        loadComponent: () =>
          import('./features/admin/utilisateurs/utilisateurs').then(
            (m) => m.Utilisateurs
          ),
        title: 'Administration — Gestion des utilisateurs',
      },
      {
        path: 'matieres',
        loadComponent: () =>
          import('./features/admin/matieres/matieres').then(
            (m) => m.Matieres
          ),
        title: 'Administration — Gestion des matières',
      },
      {
        path: 'historique',
        loadComponent: () =>
          import('./features/admin/historique/historique').then(
            (m) => m.Historique
          ),
        title: 'Administration — Traçabilité et Audit',
      },
    ],
  },

  // ===========================================================================
  // 3. ESPACE ENSEIGNANT (rôles : ENSEIGNANT ou ADMINISTRATEUR)
  // Microservices : service-pedagogique, service-generation, service-rag, service-quiz
  // ===========================================================================
  {
    path: 'enseignant',
    canActivate: [authGuard, roleGuard(['ENSEIGNANT', 'ADMINISTRATEUR'])],
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full',
      },
      {
        path: 'dashboard',
        loadComponent: () =>
          import(
            './features/enseignant/dashboard/enseignant-dashboard/enseignant-dashboard'
            ).then((m) => m.EnseignantDashboard),
        title: 'Espace Enseignant — Tableau de bord',
      },
      {
        path: 'cours',
        loadComponent: () =>
          import('./features/enseignant/cours/cours').then(
            (m) => m.Cours
          ),
        title: 'Espace Enseignant — Gestion des cours',
      },
      {
        path: 'generation',
        loadComponent: () =>
          import('./features/enseignant/generation/generation').then(
            (m) => m.Generation
          ),
        title: 'Espace Enseignant — Génération de contenus IA',
      },
      {
        path: 'rag',
        loadComponent: () =>
          import('./features/enseignant/rag/rag').then(
            (m) => m.Rag
          ),
        title: 'Espace Enseignant — Assistant RAG',
      },
      {
        path: 'quiz',
        loadComponent: () =>
          import(
            './features/enseignant/quiz/quiz-enseignant/quiz-enseignant'
            ).then((m) => m.QuizEnseignant),
        title: 'Espace Enseignant — Gestion & Génération des Quiz',
      },
    ],
  },

  // ===========================================================================
  // 4. ESPACE APPRENANT (rôle : APPRENANT ou ADMINISTRATEUR)
  // Microservices : service-pedagogique, service-quiz, service-rag
  // ===========================================================================
  {
    path: 'apprenant',
    canActivate: [authGuard, roleGuard(['APPRENANT', 'ADMINISTRATEUR'])],
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full',
      },
      {
        path: 'dashboard',
        loadComponent: () =>
          import(
            './features/apprenant/dashboard/apprenant-dashboard/apprenant-dashboard'
            ).then((m) => m.ApprenantDashboard),
        title: 'Espace Apprenant — Tableau de bord',
      },
      {
        path: 'cours',
        loadComponent: () =>
          import(
            './features/apprenant/cours/cours-apprenant/cours-apprenant'
            ).then((m) => m.CoursApprenant),
        title: 'Espace Apprenant — Mes cours',
      },
      {
        path: 'quiz',
        loadComponent: () =>
          import(
            './features/apprenant/quiz/quiz-apprenant/quiz-apprenant'
            ).then((m) => m.QuizApprenant),
        title: 'Espace Apprenant — Passer un quiz',
      },
      {
        path: 'resultats',
        loadComponent: () =>
          import('./features/apprenant/resultats/resultats').then(
            (m) => m.Resultats
          ),
        title: 'Espace Apprenant — Mes résultats',
      },
    ],
  },

  // ===========================================================================
  // 5. ROUTE PAR DÉFAUT (404 / URL inconnue)
  // ===========================================================================
  {
    path: '**',
    redirectTo: '',
  },
];
