package sn.isi.edugen.service_generation.configs;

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
 * Configuration centrale de la sécurité pour le microservice "service-generation"
 * (basé sur la pile Spring WebMVC / Servlet).
 *
 * Rôle architectural :
 * 1. Configurer ce microservice en tant que "OAuth2 Resource Server" capable de valider
 *    les jetons JWT émis par Keycloak (realm "edugen").
 * 2. Imposer une politique sans état (STATELESS) adaptée aux architectures REST/Microservices.
 * 3. Traduire les rôles Keycloak ("realm_access.roles") en autorités Spring Security ("ROLE_...").
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Désactivation de la protection CSRF (API REST stateless avec JWT)
                .csrf(AbstractHttpConfigurer::disable)

                // 2. Gestion des sessions en mode STATELESS (aucune session HTTP côté serveur)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 3. Règles d'autorisation sur les routes HTTP
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/**").permitAll()
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()
                        // Toutes les routes métier (/api/v1/generation/...) exigent un JWT Keycloak valide
                        .anyRequest().authenticated()
                )

                // 4. Configuration du serveur de ressources OAuth2 avec validation JWT Keycloak
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                );

        return http.build();
    }

    /**
     * Extrait les rôles depuis "realm_access.roles" du jeton JWT Keycloak
     * et les convertit en GrantedAuthority préfixées par "ROLE_".
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");

            if (realmAccess == null || !(realmAccess.get("roles") instanceof Collection<?> roles)) {
                return Collections.emptyList();
            }

            return roles.stream()
                    .map(Object::toString)
                    .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());
        });

        return converter;
    }
}