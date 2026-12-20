/**
 * Configuration de l'environnement de développement pour le frontend Angular d'EduGen.
 * Centralise les URLs de la passerelle API et les paramètres d'authentification Keycloak.
 */
export const environment = {
  // Indique que l'application s'exécute en mode développement (non optimisé pour la production)
  production: false,

  // URL de base de la passerelle API (passerelle-api sur le port 8080)
  // Conformément à l'architecture du mémoire, tous les appels REST du frontend passent par ce point d'entrée unique
  apiUrl: 'http://localhost:8080/api',

  // Configuration du serveur d'authentification et d'autorisation Keycloak (OAuth 2.0 / OIDC avec PKCE)
  keycloak: {
    // Adresse du serveur Keycloak exposé dans Docker
    url: 'http://localhost:8180',

    // Nom du realm Keycloak dédié à la plateforme EduGen
    realm: 'edugen',

    // Identifiant du client public configuré dans Keycloak pour l'application Angular
    clientId: 'edugen-frontend',
  },
};
