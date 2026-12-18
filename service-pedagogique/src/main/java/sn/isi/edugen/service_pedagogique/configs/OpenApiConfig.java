package sn.isi.edugen.service_pedagogique.configs;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration de la documentation OpenAPI 3 / Swagger UI pour {@code service-pedagogique}.
 * <p>
 * Expose automatiquement la spécification des 9 contrôleurs REST et de leurs DTOs.
 * </p>
 */
@Configuration // Classe de configuration Spring
public class OpenApiConfig {

    /**
     * Construit les métadonnées générales affichées dans l'interface Swagger UI.
     *
     * @return objet {@link OpenAPI} configuré pour le microservice EduGen
     */
    @Bean // Enregistre le Bean OpenAPI dans le contexte Spring
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EduGen - Service Pédagogique API")           // Titre affiché en haut de Swagger
                        .version("1.0.0")                                    // Version courante de l'API
                        .description("API REST du microservice pédagogique EduGen "
                                + "(ressources pédagogiques, cours, quiz, questions, "
                                + "réponses, validations et résultats).")    // Description fonctionnelle
                        .contact(new Contact()
                                .name("Équipe EduGen - ISI")                 // Nom du contact
                                .email("contact@edugen.sn")));               // Email de contact
    }
}