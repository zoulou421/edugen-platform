package sn.isi.edugen.service_utilisateurs.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Configuration centrale de la sécurité pour le microservice "service-utilisateurs"
 * (basé sur la pile Spring WebMVC / Servlet).
 *
 * Rôle architectural :
 * 1. Configurer ce microservice en tant que "OAuth2 Resource Server" capable de valider
 *    les jetons JWT émis par Keycloak (realm "edugen").
 * 2. Imposer une politique sans état (STATELESS) adaptée aux architectures REST/Microservices.
 * 3. Traduire les rôles Keycloak ("realm_access.roles") en autorités Spring Security ("ROLE_...").
 */
@Configuration // Indique à Spring que cette classe contient des définitions de Beans de configuration
@EnableWebSecurity // Active la chaîne de filtres de sécurité Web de Spring Security
@EnableMethodSecurity // Active la sécurité au niveau des méthodes (permet d'utiliser @PreAuthorize sur les Controllers)
public class SecurityConfig {

    /**
     * Définit la chaîne de filtres de sécurité HTTP (SecurityFilterChain) appliquée
     * à toutes les requêtes entrantes vers ce microservice.
     *
     * @param http Objet constructeur fourni par Spring Security pour paramétrer la sécurité Web
     * @return La chaîne de filtres compilée et prête à intercepter les requêtes
     * @throws Exception En cas d'erreur de configuration de la sécurité
     */
    @Bean // Expose cette configuration dans le conteneur IoC de Spring
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Désactivation de la protection CSRF (Cross-Site Request Forgery) :
                // En architecture API REST pure avec jetons JWT dans l'en-tête "Authorization",
                // les navigateurs n'envoient pas automatiquement de cookies de session : le risque CSRF n'existe pas.
                .csrf(AbstractHttpConfigurer::disable)

                // 2. Gestion des sessions en mode STATELESS (sans état) :
                // Le serveur ne crée ni ne stocke aucune session HTTP en mémoire (pas de JSESSIONID).
                // Chaque requête HTTP est totalement indépendante et doit porter son propre jeton JWT.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 3. Règles d'autorisation sur les routes HTTP (URLs) :
                .authorizeHttpRequests(auth -> auth
                        // Autorise l'accès libre (sans jeton) aux sondes de supervision Spring Boot Actuator
                        // (nécessaire pour que Eureka, Docker ou Kubernetes vérifient la santé du service)
                        .requestMatchers("/actuator/**").permitAll()
                        // Autorise l'accès libre à la documentation interactive OpenAPI 3 / Swagger UI
                        // (les appels d'API exécutés depuis Swagger exigeront toujours un jeton JWT valide)
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()
                        // Exige un jeton JWT valide pour absolument toutes les autres routes de l'API (/api/v1/...)
                        .anyRequest().authenticated()
                )

                // 4. Configuration du serveur de ressources OAuth2 avec validation JWT :
                // Spring va télécharger automatiquement les clés publiques (JWKS) de Keycloak via l'URL
                // "issuer-uri" de application.yaml pour vérifier l'authenticité et la non-expiration du JWT,
                // puis utiliser notre convertisseur personnalisé pour extraire les rôles de l'utilisateur.
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                );

        // Construit et retourne la chaîne de filtres finale
        return http.build();
    }

    /**
     * Définit le convertisseur chargé d'extraire les rôles contenus dans le payload JSON
     * du jeton JWT Keycloak et de les transformer en objets GrantedAuthority compréhensibles
     * par Spring Security.
     *
     * Structure typique d'un jeton JWT Keycloak :
     * {
     *   "sub": "3b0fce37-95d3-4459-86d0-6f2050f17c25",
     *   "email": "admin@isi.sn",
     *   "realm_access": {
     *     "roles": ["ADMINISTRATEUR", "offline_access", "uma_authorization"]
     *   }
     * }
     *
     * @return Le convertisseur configuré pour Spring Security
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        // Instanciation du convertisseur standard de Spring Security
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

        // Définition de la logique d'extraction des autorités (rôles) à partir de l'objet Jwt décodé
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            // Récupère le claim (champ JSON) "realm_access" sous forme de Map clé-valeur
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");

            // Vérification de sécurité : si "realm_access" est absent ou si "roles" n'est pas une liste/collection,
            // on retourne une liste vide d'autorités (l'utilisateur est authentifié mais n'a aucun rôle)
            if (realmAccess == null || !(realmAccess.get("roles") instanceof Collection<?> roles)) {
                return Collections.emptyList();
            }

            // Parcours fonctionnel (Stream API Java) de chaque rôle trouvé dans Keycloak :
            return roles.stream()
                    // Convertit chaque élément en chaîne de caractères (ex: "ADMINISTRATEUR")
                    .map(Object::toString)
                    // Ajoute le préfixe "ROLE_" si absent (convention obligatoire pour que @PreAuthorize("hasRole('ADMINISTRATEUR')") fonctionne)
                    .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
                    // Encapsule la chaîne finale (ex: "ROLE_ADMINISTRATEUR") dans un objet SimpleGrantedAuthority
                    .map(SimpleGrantedAuthority::new)
                    // Rassemble le tout dans une Collection<GrantedAuthority> retournée à Spring Security
                    .collect(Collectors.toList());
        });

        return converter;
    }
}