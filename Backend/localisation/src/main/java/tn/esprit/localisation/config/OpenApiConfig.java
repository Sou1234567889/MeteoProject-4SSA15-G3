package tn.esprit.localisation.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.OAuthFlow;
import io.swagger.v3.oas.models.security.OAuthFlows;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String issuerUri;

    @Bean
    public OpenAPI localisationOpenAPI() {

        String bearerScheme = "bearerAuth";
        String oauthScheme = "keycloak";

        String base = issuerUri.endsWith("/") ? issuerUri.substring(0, issuerUri.length() - 1) : issuerUri;

        return new OpenAPI()

                .info(new Info()
                        .title("Service Localisation API")
                        .description("Gestion des pays, régions et villes pour l'application météo")
                        .version("1.0.0"))

                .addSecurityItem(new SecurityRequirement().addList(bearerScheme))
                .addSecurityItem(new SecurityRequirement().addList(oauthScheme))

                .components(
                        new Components()
                                .addSecuritySchemes(
                                        bearerScheme,
                                        new SecurityScheme()
                                                .name(bearerScheme)
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT")
                                )
                                .addSecuritySchemes(
                                        oauthScheme,
                                        new SecurityScheme()
                                                .name(oauthScheme)
                                                .type(SecurityScheme.Type.OAUTH2)
                                                .flows(new OAuthFlows().implicit(
                                                        new OAuthFlow()
                                                                .authorizationUrl(base + "/protocol/openid-connect/auth")
                                                ))
                                )
                );
    }
}
