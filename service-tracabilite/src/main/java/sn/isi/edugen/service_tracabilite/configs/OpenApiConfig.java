package sn.isi.edugen.service_tracabilite.configs;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration de la documentation interactive OpenAPI 3 / Swagger UI pour "service-tracabilite"
 * (contrainte de qualité CQ8 / résultat attendu RNF9 du mémoire).
 *
 * Rôle architectural :
 * 1. Générer automatiquement la spécification OpenAPI 3 des endpoints de traçabilité.
 * 2. Ajouter le bouton "Authorize" (Bearer JWT) dans Swagger UI pour tester les routes protégées
 *    avec un jeton Keycloak directement depuis le navigateur.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Construit la configuration OpenAPI 3 personnalisée du microservice.
     *
     * @return Instance configurée de {@link OpenAPI}
     */
    @Bean
    public OpenAPI customOpenAPI() {
        // Nom interne du schéma de sécurité référencé dans la documentation Swagger
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                // Métadonnées descriptives affichées en tête de la page Swagger UI
                .info(new Info()
                        .title("EduGen - API Service Traçabilité & Audit")
                        .version("1.0.0")
                        .description("Documentation interactive des endpoints de consultation de l'historique d'audit de la plateforme EduGen (F13, F14).")
                        .contact(new Contact()
                                .name("Équipe EduGen - ISI")
                                .email("contact@edugen.sn")))
                // Applique l'exigence d'authentification JWT par défaut sur tous les endpoints documentés
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                // Définit le schéma HTTP Bearer JWT dans les composants OpenAPI
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Collez ici votre jeton JWT Keycloak (sans le préfixe 'Bearer ').")
                        ));
    }
}