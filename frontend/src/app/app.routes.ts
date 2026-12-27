import { Routes } from '@angular/router';
import { authGuard, roleGuard } from './core/auth/auth.guard';

/**
 * Configuration complète des routes de l'application EduGen.
 * - authGuard : vérifie que l'utilisateur est authentifié via Keycloak (sinon redirection login).
 * - roleGuard : cloisonnement strict par rôle selon le BPMN du mémoire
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
  // 2. ESPACE ADMINISTRATEUR (rôle strict : ADMINISTRATEUR)
  // Microservices : service-utilisateurs, service-tracabilite, service-rag, service-generation (config P4)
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
        path: 'rag',
        loadComponent: () =>
          import('./features/admin/rag/rag').then(
            (m) => m.Rag
          ),
        title: 'Administration — Ressources & Indexation RAG',
      },
      {
        path: 'configuration-ia',
        loadComponent: () =>
          import('./features/admin/configuration-ia/configuration-ia').then(
            (m) => m.ConfigurationIa
          ),
        title: 'Administration — Configuration du moteur IA',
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
  // 3. ESPACE ENSEIGNANT (rôle strict : ENSEIGNANT)
  // Microservices : service-pedagogique, service-quiz (validation pédagogique P12)
  // ===========================================================================
  {
    path: 'enseignant',
    canActivate: [authGuard, roleGuard(['ENSEIGNANT'])],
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
        path: 'quiz',
        loadComponent: () =>
          import(
            './features/enseignant/quiz/quiz-enseignant/quiz-enseignant'
            ).then((m) => m.QuizEnseignant),
        title: 'Espace Enseignant — Gestion & Validation des Quiz',
      },
    ],
  },

  // ===========================================================================
  // 4. ESPACE APPRENANT (rôle strict : APPRENANT)
  // Microservices : service-pedagogique, service-generation (P6/P9), service-quiz
  // ===========================================================================
  {
    path: 'apprenant',
    canActivate: [authGuard, roleGuard(['APPRENANT'])],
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
        path: 'generation',
        loadComponent: () =>
          import('./features/apprenant/generation/generation').then(
            (m) => m.Generation
          ),
        title: 'Espace Apprenant — Génération de contenus IA',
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
