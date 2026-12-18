package sn.isi.edugen.service_pedagogique.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration CORS (Cross-Origin Resource Sharing) pour {@code service-pedagogique}.
 * <p>
 * Permet au frontend Angular (en développement sur {@code localhost:4200}) et à la passerelle
 * API Gateway d'appeler les endpoints REST {@code /api/**} sans blocage du navigateur.
 * </p>
 */
@Configuration // Indique à Spring que cette classe déclare des Beans de configuration
public class CorsConfig {

    /**
     * Définit les règles CORS globales pour l'ensemble des contrôleurs REST du microservice.
     *
     * @return instance de {@link WebMvcConfigurer} contenant les autorisations CORS
     */
    @Bean // Enregistre le configurateur dans le contexte Spring
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")                      // Applique la règle à tous les endpoints /api/...
                        .allowedOrigins(                            // Origines autorisées à appeler l'API
                                "http://localhost:4200",            // Frontend Angular (dev)
                                "http://localhost:8080"             // API Gateway EduGen (dev)
                        )
                        .allowedMethods(                            // Verbes HTTP autorisés
                                "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
                        )
                        .allowedHeaders("*")                        // Autorise tous les en-têtes (ex: Authorization, Content-Type)
                        .allowCredentials(true)                     // Autorise l'envoi de cookies / tokens d'authentification
                        .maxAge(3600);                              // Durée de mise en cache de la requête preflight (1 heure)
            }
        };
    }
}