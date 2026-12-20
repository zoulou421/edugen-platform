import { Injectable } from '@angular/core';
import Keycloak from 'keycloak-js';
import { environment } from '../../../environments/environment';

/**
 * Service d'authentification centralisé pour EduGen.
 * Encapsule la bibliothèque keycloak-js pour gérer la connexion OIDC/PKCE,
 * la récupération du jeton JWT, le rafraîchissement automatique et la lecture des rôles.
 */
@Injectable({
  providedIn: 'root', // Disponible en singleton dans toute l'application Angular
})
export class AuthService {
  // Instance Keycloak configurée avec les paramètres de environment.ts
  private keycloak: Keycloak;

  // Indique si l'utilisateur est actuellement authentifié
  private authenticated = false;

  constructor() {
    // Initialisation de l'instance Keycloak avec l'URL, le realm et le clientId d'EduGen
    this.keycloak = new Keycloak({
      url: environment.keycloak.url,
      realm: environment.keycloak.realm,
      clientId: environment.keycloak.clientId,
    });
  }

  /**
   * Initialise la connexion avec Keycloak au démarrage de l'application Angular.
   * Retourne true si l'utilisateur est connecté, false sinon.
   */
  async init(): Promise<boolean> {
    try {
      this.authenticated = await this.keycloak.init({
        // check-sso : vérifie silencieusement si une session existe déjà sans forcer la redirection
        onLoad: 'check-sso',
        // Active PKCE (S256) pour sécuriser le flux Authorization Code dans un client public (SPA)
        pkceMethod: 'S256',
        // Désactive la vérification par iframe (évite des blocages CORS/cookies en local)
        checkLoginIframe: false,
      });

      // Si l'utilisateur est connecté, on met en place le rafraîchissement automatique du jeton
      if (this.authenticated) {
        this.setupTokenRefresh();
      }

      return this.authenticated;
    } catch (error) {
      console.error('Erreur lors de l\'initialisation de Keycloak :', error);
      return false;
    }
  }

  /**
   * Planifie un rafraîchissement régulier du jeton JWT avant son expiration.
   */
  private setupTokenRefresh(): void {
    setInterval(() => {
      // updateToken(30) rafraîchit le jeton s'il expire dans moins de 30 secondes
      this.keycloak.updateToken(30).catch(() => {
        console.warn('Impossible de rafraîchir le jeton Keycloak, redirection vers la connexion.');
        this.login();
      });
    }, 60000); // Vérification toutes les 60 secondes
  }

  /**
   * Redirige l'utilisateur vers la page de connexion Keycloak.
   */
  login(): Promise<void> {
    return this.keycloak.login({
      // Redirige vers l'accueil de l'application après une connexion réussie
      redirectUri: window.location.origin,
    });
  }

  /**
   * Déconnecte l'utilisateur de Keycloak et de l'application Angular.
   */
  logout(): Promise<void> {
    return this.keycloak.logout({
      // Redirige vers la racine de l'application après déconnexion
      redirectUri: window.location.origin,
    });
  }

  /**
   * Indique si l'utilisateur courant est authentifié.
   */
  isAuthenticated(): boolean {
    return this.authenticated && !!this.keycloak.authenticated;
  }

  /**
   * Retourne le jeton JWT (Access Token) valide pour les appels REST vers passerelle-api.
   * Rafraîchit le jeton si nécessaire avant de le retourner.
   */
  async getToken(): Promise<string | undefined> {
    if (!this.isAuthenticated()) {
      return undefined;
    }
    try {
      // Rafraîchit le jeton s'il lui reste moins de 30 secondes de validité
      await this.keycloak.updateToken(30);
      return this.keycloak.token;
    } catch (error) {
      console.error('Erreur lors de la récupération du jeton JWT :', error);
      return undefined;
    }
  }

  /**
   * Retourne les informations de base du profil utilisateur extraites du jeton JWT.
   */
  getUserInfo(): { username?: string; email?: string; fullName?: string } {
    const tokenParsed = this.keycloak.tokenParsed as any;
    return {
      username: tokenParsed?.preferred_username,
      email: tokenParsed?.email,
      fullName: tokenParsed?.name,
    };
  }

  /**
   * Retourne la liste des rôles Keycloak (realm roles) attribués à l'utilisateur.
   */
  getRoles(): string[] {
    return this.keycloak.realmAccess?.roles ?? [];
  }

  /**
   * Vérifie si l'utilisateur possède un rôle donné (ex: 'ADMIN', 'ENSEIGNANT', 'APPRENANT').
   */
  hasRole(role: string): boolean {
    return this.getRoles().includes(role);
  }
}
