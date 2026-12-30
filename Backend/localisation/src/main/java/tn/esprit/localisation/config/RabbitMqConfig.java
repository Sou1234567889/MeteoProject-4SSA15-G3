package tn.esprit.localisation.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Declares the exchange used by Localisation.
 * Spring's RabbitAdmin creates it on the broker at startup if it does not exist.
 */
@Configuration
public class RabbitMqConfig {

    public static final String EXCHANGE = "meteo.events";
    public static final String VILLE_CREEE_KEY = "localisation.ville.creee";

    @Bean
    public TopicExchange meteoEventsExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }
}
