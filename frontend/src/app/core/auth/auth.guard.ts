import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

/**
 * Guard d'authentification fonctionnel (Angular standalone).
 * Protège une route en vérifiant que l'utilisateur est connecté via Keycloak.
 * S'il n'est pas connecté, il est automatiquement redirigé vers la page de connexion Keycloak.
 */
export const authGuard: CanActivateFn = async () => {
  const authService = inject(AuthService);

  // Si l'utilisateur est déjà authentifié, on autorise l'accès à la route
  if (authService.isAuthenticated()) {
    return true;
  }

  // Sinon, on déclenche la redirection vers Keycloak pour se connecter
  await authService.login();
  return false;
};

/**
 * Guard d'autorisation par rôle (Role-Based Access Control).
 * Permet de restreindre l'accès à une route selon les rôles Keycloak (ex: ADMIN, ENSEIGNANT, APPRENANT).
 *
 * Exemple d'utilisation dans app.routes.ts :
 * {
 *   path: 'admin',
 *   component: AdminComponent,
 *   canActivate: [authGuard, roleGuard(['ADMIN'])],
 * }
 */
export const roleGuard = (allowedRoles: string[]): CanActivateFn => {
  return () => {
    const authService = inject(AuthService);
    const router = inject(Router);

    // Vérifie si l'utilisateur possède au moins un des rôles requis
    const hasAccess = allowedRoles.some((role) => authService.hasRole(role));

    if (hasAccess) {
      return true;
    }

    // Accès refusé : redirection vers la page d'accueil (ou une page /unauthorized si tu en crées une)
    return router.createUrlTree(['/']);
  };
};
