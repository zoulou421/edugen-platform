package sn.isi.edugen.service_generation.configs;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration de la documentation OpenAPI 3 / Swagger UI pour le microservice "service-generation".
 *
 * Rôle architectural :
 * 1. Décrire les métadonnées de l'API REST dans l'interface graphique Swagger UI.
 * 2. Configurer le schéma d'authentification "Bearer JWT" afin de pouvoir tester
 *    les endpoints protégés par Keycloak directement depuis le navigateur.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Définit le contrat OpenAPI 3 exposé sur /v3/api-docs et affiché dans /swagger-ui/index.html.
     *
     * @return Instance configurée d'OpenAPI intégrant la sécurité Bearer JWT
     */
    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("EduGen - API Service Génération (RAG & LLM)")
                        .version("1.0.0")
                        .description("Documentation interactive des endpoints de génération pédagogique (F7, F8) et de configuration du moteur d'IA (F15).")
                        .contact(new Contact()
                                .name("Équipe EduGen - ISI")
                                .email("contact@edugen.sn")))
                // Ajoute l'exigence de sécurité JWT globalement sur tous les endpoints Swagger
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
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