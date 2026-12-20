import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { from, switchMap } from 'rxjs';
import { AuthService } from './auth.service';
import { environment } from '../../../environments/environment';

/**
 * Intercepteur HTTP fonctionnel (Angular 15+ / standalone).
 * Ajoute automatiquement le jeton JWT Keycloak dans l'en-tête Authorization
 * pour toutes les requêtes dirigées vers la passerelle API (passerelle-api).
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  // Injection du service d'authentification Keycloak
  const authService = inject(AuthService);

  // On n'ajoute le jeton que pour les appels vers notre passerelle API
  if (!req.url.startsWith(environment.apiUrl)) {
    return next(req);
  }

  // Conversion de la Promise getToken() en Observable pour l'intégrer au flux HttpClient
  return from(authService.getToken()).pipe(
    switchMap((token) => {
      // Si un jeton JWT valide est disponible, on clone la requête en ajoutant l'en-tête Bearer
      if (token) {
        const authReq = req.clone({
          setHeaders: {
            Authorization: `Bearer ${token}`,
          },
        });
        return next(authReq);
      }

      // Sinon, on laisse passer la requête telle quelle (passerelle-api renverra 401 si protégée)
      return next(req);
    })
  );
};
