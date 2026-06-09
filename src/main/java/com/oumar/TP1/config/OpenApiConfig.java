package com.oumar.TP1.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;

/**
 * Métadonnées globales de la documentation OpenAPI.
 *
 * <p>Bonne pratique : centraliser le titre, la version et le contact de l'API
 * dans un seul bean. Swagger UI est disponible sur {@code /swagger-ui.html}
 * et la spécification JSON sur {@code /v3/api-docs}.</p>
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI productOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Produits - TP1")
                        .description("API REST de démonstration des bonnes pratiques Spring Boot")
                        .version("1.0.0")
                        .contact(new Contact().name("Oumar").email("medykhlil@gmail.com"))
                        .license(new License().name("MIT")));
    }
}
