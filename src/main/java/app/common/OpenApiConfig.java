package app.common;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Déclare dans Swagger le mécanisme JWT Bearer utilisé pour protéger les routes REST. */
@Configuration
public class OpenApiConfig {
    public static final String JWT_SCHEME = "bearerAuth";

    @Bean
    OpenAPI projectFlowOpenApi() {
        return new OpenAPI()
            .info(new Info().title("Project-Flow API").version("v1")
                .description("API de gestion de projets protégée par un token JWT Bearer."))
            .components(new Components().addSecuritySchemes(JWT_SCHEME,
                new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
            .addSecurityItem(new SecurityRequirement().addList(JWT_SCHEME));
    }
}
