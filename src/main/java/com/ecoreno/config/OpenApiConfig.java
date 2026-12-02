package com.ecoreno.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Configuration
@SecurityScheme(
        name = "basicAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "basic"
)
public class OpenApiConfig {
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EcoReno API")
                        .description("""
                                Renovation project management API with modules for:
                                - Projects (full CRUD)
                                - Clients (create & list)
                                - Employees (list)
                                Includes CSRF token endpoint for frontend integration.
                                Auth: Basic Auth.""")
                        .version("1.0"));
    }

    @Component
    @Profile("prod")
    @OpenAPIDefinition(servers = @Server(url = "https://ocp4.vocaltech.fr"))
    public static class ProdOpenAPIDefinitionConfiguration {
    }

    @Component
    @Profile("dev")
    @OpenAPIDefinition(servers = @Server(url = "http://localhost:8080"))
    public static class DevOpenAPIDefinitionConfiguration {
    }
}
