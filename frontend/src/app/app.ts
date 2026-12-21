import { Component, inject, signal } from '@angular/core';
import {RouterLink, RouterLinkActive, RouterOutlet} from '@angular/router';
import { AuthService } from './core/auth/auth.service';

@Component({
  // RouterOutlet affiche les composants des routes actives ; RouterLink active les liens routerLink="..." dans app.html
  imports: [RouterOutlet, RouterLink,RouterLinkActive],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App {
  // Titre de l'application (géré avec un Signal Angular)
  protected readonly title = signal('edugen-frontend');

  // Injection du service d'authentification Keycloak (accessible directement dans app.html)
  protected readonly authService = inject(AuthService);

  /**
   * Redirige l'utilisateur vers la page de connexion Keycloak.
   */
  login(): void {
    this.authService.login();
  }

  /**
   * Déconnecte l'utilisateur de Keycloak et le ramène à l'accueil.
   */
  logout(): void {
    this.authService.logout();
  }
}
