package sn.isi.edugen.service_pedagogique.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuration de sécurité HTTP pour {@code service-pedagogique}.
 * <p>
 * Autorise l'accès public aux endpoints de supervision ({@code /actuator/**}),
 * à la documentation OpenAPI/Swagger, ainsi que temporairement aux routes métier
 * ({@code /api/**}) pour faciliter les tests locaux.
 * </p>
 */
@Configuration      // Classe de configuration Spring
@EnableWebSecurity  // Active la configuration personnalisée de Spring Security
public class SecurityConfig {

    /**
     * Définit la chaîne de filtres de sécurité HTTP.
     *
     * @param http objet {@link HttpSecurity} à configurer
     * @return chaîne de filtres construite
     * @throws Exception en cas d'erreur de configuration
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) // Désactive CSRF pour une API REST stateless
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/actuator/**",        // Endpoints Actuator (health, info, etc.)
                                "/swagger-ui.html",    // Page d'entrée Swagger UI
                                "/swagger-ui/**",      // Ressources statiques Swagger UI
                                "/v3/api-docs/**",     // Spécification OpenAPI JSON
                                "/api/**"              // Temporaire pour tester les endpoints REST en local
                        ).permitAll()                  // Accès public sans authentification
                        .anyRequest().authenticated()  // Toute autre requête nécessite une authentification
                );
        return http.build();
    }
}