package tn.esprit.statistiqueservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE =
            "meteo.exchange";

    public static final String STATISTIQUES_QUEUE =
            "meteo.statistiques.queue";

    public static final String ROUTING_KEY =
            "meteo.updated";

    @Bean
    public TopicExchange meteoExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue statistiquesQueue() {
        return new Queue(STATISTIQUES_QUEUE, true);
    }

    @Bean
    public Binding statistiquesBinding() {
        return BindingBuilder
                .bind(statistiquesQueue())
                .to(meteoExchange())
                .with(ROUTING_KEY);
    }
}