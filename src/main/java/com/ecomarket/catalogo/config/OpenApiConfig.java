package com.ecomarket.catalogo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuracion central de OpenAPI / Swagger para el microservicio.
 * Expone la documentacion interactiva en:
 * - Swagger UI: http://localhost:8084/swagger-ui.html
 * - OpenAPI JSON: http://localhost:8084/v3/api-docs
 */
@Configuration
public class OpenApiConfig {

        @Bean
        public OpenAPI customOpenAPI() {
                return new OpenAPI()
                                .info(new Info()
                                                .title("MS CatÃ¡logo API")
                                                .version("1.0.0")
                                                .description("API del microservicio de CatÃ¡logo. Gestiona categorÃ­as, productos y reseÃ±as de EcoMarket SPA."))
                                .servers(List.of(
                                                new Server().url("http://localhost:8084").description("Servidor local"),
                                                new Server().url("http://localhost:8081").description("API Gateway")))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("bearerAuth", new io.swagger.v3.oas.models.security.SecurityScheme()
                                .type(io.swagger.v3.oas.models.security.SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new io.swagger.v3.oas.models.security.SecurityRequirement().addList("bearerAuth"));
    }
}

