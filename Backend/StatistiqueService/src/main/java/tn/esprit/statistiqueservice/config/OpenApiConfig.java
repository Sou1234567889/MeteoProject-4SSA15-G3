package tn.esprit.statistiqueservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI statistiquesOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Service Statistiques API")
                .description("Calcul des moyennes, extrêmes, tendances et génération des rapports météo")
                .version("1.0.0"));
    }
}
