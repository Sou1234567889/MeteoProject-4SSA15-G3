package tn.esprit.UsersService.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI usersOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Users Service API")
                        .description(
                                "Gestion des utilisateurs, roles et cles API")
                        .version("1.0"));
    }
}