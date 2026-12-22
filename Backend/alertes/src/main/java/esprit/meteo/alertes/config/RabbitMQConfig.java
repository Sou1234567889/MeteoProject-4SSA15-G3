package esprit.meteo.alertes.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Reception des evenements Meteo
    public static final String EXCHANGE = "meteo.exchange";
    public static final String ALERTES_QUEUE = "meteo.alertes.queue";
    public static final String ROUTING_KEY = "meteo.updated";

    // Envoi des alertes vers Notifications
    public static final String ALERTE_EXCHANGE = "alerte.exchange";
    public static final String NOTIFICATIONS_QUEUE = "alerte.notifications.queue";
    public static final String ALERTE_ROUTING_KEY = "alerte.created";

    @Bean
    public TopicExchange meteoExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue alertesQueue() {
        return new Queue(ALERTES_QUEUE, true);
    }

    @Bean
    public Binding alertesBinding() {
        return BindingBuilder
                .bind(alertesQueue())
                .to(meteoExchange())
                .with(ROUTING_KEY);
    }

    @Bean
    public TopicExchange alerteExchange() {
        return new TopicExchange(ALERTE_EXCHANGE);
    }

    @Bean
    public Queue notificationsQueue() {
        return new Queue(NOTIFICATIONS_QUEUE, true);
    }

    @Bean
    public Binding notificationsBinding() {
        return BindingBuilder
                .bind(notificationsQueue())
                .to(alerteExchange())
                .with(ALERTE_ROUTING_KEY);
    }
}