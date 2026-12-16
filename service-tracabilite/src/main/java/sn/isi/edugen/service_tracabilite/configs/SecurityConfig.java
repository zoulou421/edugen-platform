package sn.isi.edugen.service_tracabilite.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Configuration centrale de la sécurité pour le microservice "service-tracabilite"
 * (contrainte de qualité CQ2 / résultat attendu RNF2 du mémoire).
 *
 * Rôle architectural :
 * 1. Configurer ce microservice en tant que "OAuth2 Resource Server" validant la signature
 *    et l'expiration des jetons JWT émis par Keycloak (realm "edugen").
 * 2. Imposer une politique sans état (STATELESS) adaptée aux API REST distribuées.
 * 3. Extraire les rôles Keycloak ("realm_access.roles") et les convertir en autorités
 *    Spring Security ("ROLE_...") afin d'activer les annotations @PreAuthorize.
 */
@Configuration // Indique à Spring que cette classe déclare des Beans de configuration
@EnableWebSecurity // Active la sécurité Web de Spring Security
@EnableMethodSecurity // Active le contrôle d'accès au niveau des méthodes (@PreAuthorize)
public class SecurityConfig {

    /**
     * Définit la chaîne de filtres de sécurité HTTP (SecurityFilterChain) appliquée
     * à toutes les requêtes entrantes vers ce microservice.
     *
     * @param http Objet constructeur fourni par Spring Security
     * @return La chaîne de filtres compilée et prête à filtrer les requêtes
     * @throws Exception En cas d'erreur de configuration
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Désactivation de la protection CSRF (inutile pour une API REST stateless authentifiée par JWT)
                .csrf(AbstractHttpConfigurer::disable)

                // 2. Politique de session STATELESS : aucune session HTTP n'est créée en mémoire côté serveur
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 3. Règles d'autorisation par route HTTP :
                .authorizeHttpRequests(auth -> auth
                        // Autorise librement les sondes de santé Spring Boot Actuator (supervision Eureka / Docker)
                        .requestMatchers("/actuator/**").permitAll()
                        // Autorise l'accès à l'interface graphique Swagger UI et au contrat OpenAPI JSON
                        // (l'exécution des requêtes protégées depuis Swagger exigera toujours un jeton JWT)
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()
                        // Exige un jeton JWT valide pour toutes les autres routes (/api/v1/historique/**)
                        .anyRequest().authenticated()
                )

                // 4. Activation de la validation des jetons JWT via les clés publiques (JWKS) de Keycloak
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                );

        return http.build();
    }

    /**
     * Convertit les rôles contenus dans le claim JSON "realm_access.roles" du jeton JWT Keycloak
     * en objets {@link SimpleGrantedAuthority} préfixés par "ROLE_" pour Spring Security.
     *
     * @return Le convertisseur configuré pour Spring Security
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            // Extraction du bloc JSON "realm_access" du payload JWT
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");

            // Si aucun bloc realm_access ou aucune liste de rôles n'est présente, retourne une liste vide
            if (realmAccess == null || !(realmAccess.get("roles") instanceof Collection<?> roles)) {
                return Collections.emptyList();
            }

            // Transformation de chaque rôle Keycloak (ex : "ADMINISTRATEUR") en "ROLE_ADMINISTRATEUR"
            return roles.stream()
                    .map(Object::toString)
                    .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());
        });

        return converter;
    }
}