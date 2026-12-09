package tn.esprit.abonnement.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI abonnementOpenApi(@Value("${server.port:8086}") String port) {
        return new OpenAPI()
                .info(new Info()
                        .title("Service Abonnement API")
                        .version("1.0.0")
                        .description("Microservice Abonnement de MeteoProject : souscription aux alertes "
                                + "meteo par ville et categorie (CHALEUR, PLUIE, VENT, ORAGE, FROID), "
                                + "activation, suspension et annulation.")
                        .contact(new Contact().name("Nadim Sboui - 4SSA15-G3")))
                .servers(List.of(
                        new Server().url("http://localhost:" + port).description("Acces direct au microservice"),
                        new Server().url("http://localhost:8085").description("Via l'API Gateway")));
    }
}
