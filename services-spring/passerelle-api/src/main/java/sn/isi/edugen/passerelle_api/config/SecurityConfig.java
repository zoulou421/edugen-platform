package sn.isi.edugen.passerelle_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Configuration de sécurité réactive (WebFlux) de la passerelle API.
 * Autorise les requêtes preflight CORS (OPTIONS), les sondes Actuator
 * et valide les jetons JWT Keycloak sur toutes les routes métier.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        http
                .cors(Customizer.withDefaults())
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchanges -> exchanges
                        // Indispensable pour les requêtes preflight CORS envoyées par Angular
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // Routes publiques pour la supervision
                        .pathMatchers("/actuator/**").permitAll()
                        // Toutes les autres requêtes exigent un JWT valide émis par Keycloak
                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults())
                );

        return http.build();
    }
}