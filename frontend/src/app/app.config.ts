import {
  ApplicationConfig,
  inject,
  provideAppInitializer,
  provideBrowserGlobalErrorListeners,
} from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';

import { routes } from './app.routes';
import { AuthService } from './core/auth/auth.service';
import { authInterceptor } from './core/auth/auth.interceptor';

/**
 * Configuration principale de l'application Angular (mode standalone).
 * Enregistre la gestion globale des erreurs, le routeur, le client HTTP avec
 * l'intercepteur JWT Keycloak, ainsi que l'initialisation de Keycloak au démarrage.
 */
export const appConfig: ApplicationConfig = {
  providers: [
    // Écoute et capture les erreurs globales non interceptées dans le navigateur
    provideBrowserGlobalErrorListeners(),

    // Enregistrement des routes de l'application définies dans app.routes.ts
    provideRouter(routes),

    // Enregistrement de HttpClient avec l'intercepteur fonctionnel authInterceptor
    // Chaque requête vers passerelle-api (http://localhost:8080/api) recevra automatiquement le Bearer token
    provideHttpClient(withInterceptors([authInterceptor])),

    // Initialisation de Keycloak au démarrage de l'application (remplace APP_INITIALIZER)
    // Angular attend la fin de authService.init() avant d'afficher les composants
    provideAppInitializer(() => {
      const authService = inject(AuthService);
      return authService.init();
    }),
  ],
};
