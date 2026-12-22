package tn.esprit.meteoservice.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;

@Configuration
public class RabbitMQConfig {



    public static final String EXCHANGE = "meteo.exchange";

    public static final String ALERTES_QUEUE =
            "meteo.alertes.queue";

    public static final String STATISTIQUES_QUEUE =
            "meteo.statistiques.queue";

    public static final String ROUTING_KEY =
            "meteo.updated";

    @Bean
    public TopicExchange meteoExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue alertesQueue() {
        return new Queue(ALERTES_QUEUE, true);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public Queue statistiquesQueue() {
        return new Queue(STATISTIQUES_QUEUE, true);
    }

    @Bean
    public Binding alertesBinding() {
        return BindingBuilder.bind(alertesQueue())
                .to(meteoExchange())
                .with(ROUTING_KEY);
    }

    @Bean
    public Binding statistiquesBinding() {
        return BindingBuilder.bind(statistiquesQueue())
                .to(meteoExchange())
                .with(ROUTING_KEY);
    }
}