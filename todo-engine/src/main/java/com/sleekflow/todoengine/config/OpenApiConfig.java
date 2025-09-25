package com.sleekflow.todoengine.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI/Swagger configuration
 * Configures API documentation with JWT authentication support
 */
@Configuration
public class OpenApiConfig {

    /**
     * Configure OpenAPI specification for Swagger UI
     * @return OpenAPI configuration with JWT authentication
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("TODOs Engine API")
                        .description("Real-time collaborative TODOs list application API documentation")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("TODOs Engine Team")
                                .email("support@sleekflow.io")
                                .url("https://sleekflow.io/")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT authentication, format: Bearer {token}")));
    }
}
