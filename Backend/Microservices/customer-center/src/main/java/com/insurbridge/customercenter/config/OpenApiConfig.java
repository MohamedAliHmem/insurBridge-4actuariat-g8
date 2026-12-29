package com.insurbridge.customercenter.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/** Documentation Swagger de MS1, ouverte depuis la Gateway : http://localhost:8089/swagger-ui.html */
@Configuration
public class OpenApiConfig {

    private static final String BEARER = "bearerAuth";

    @Bean
    public OpenAPI customerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Customer Service")
                        .description("MS1 - Gestion du cycle de vie des clients InsurBridge et espace du client connecté")
                        .version("1.0.0"))
                // Les essais passent par la Gateway, jamais directement par le port 8081
                .servers(List.of(new Server().url("http://localhost:8089").description("API Gateway")))
                // Bouton « Authorize » : le jeton Keycloak est ajouté à chaque requête
                .addSecurityItem(new SecurityRequirement().addList(BEARER))
                .components(new Components()
                        .addSecuritySchemes(BEARER, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Jeton d'accès délivré par Keycloak (realm insurbridge)"))
                        .addSchemas("ApiError", errorSchema())
                        // Réponses d'erreur communes, réutilisées dans les contrôleurs avec « ref »
                        .addResponses("BadRequest", error("Données invalides ou règle métier non respectée"))
                        .addResponses("Unauthorized", new ApiResponse().description("Jeton absent, invalide ou expiré"))
                        .addResponses("Forbidden", new ApiResponse().description("Le rôle de l'utilisateur ne permet pas cette action"))
                        .addResponses("NotFound", error("Client introuvable"))
                        .addResponses("Conflict", error("Numéro d'identité ou email déjà utilisé"))
                        .addResponses("Unavailable", error("Un microservice appelé avec OpenFeign ne répond pas")));
    }

    private static ApiResponse error(String description) {
        return new ApiResponse().description(description).content(new Content().addMediaType("application/json",
                new MediaType().schema(new Schema<>().$ref("#/components/schemas/ApiError"))));
    }

    /** Même format que GlobalExceptionHandler. */
    private static Schema<?> errorSchema() {
        return new ObjectSchema()
                .addProperty("timestamp", new StringSchema().format("date-time"))
                .addProperty("status", new IntegerSchema().example(404))
                .addProperty("error", new StringSchema().example("Not Found"))
                .addProperty("message", new StringSchema().example("Client introuvable : 99"))
                .addProperty("errors", new ObjectSchema().additionalProperties(new StringSchema())
                        .description("Champ -> message, seulement si des champs sont invalides"));
    }
}
