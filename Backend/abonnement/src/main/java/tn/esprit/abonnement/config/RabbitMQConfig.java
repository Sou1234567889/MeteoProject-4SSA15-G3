
package tn.esprit.abonnement.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String ABONNEMENT_EXCHANGE =
            "abonnement.exchange";

    public static final String NOTIFICATIONS_QUEUE =
            "abonnement.notifications.queue";

    public static final String ABONNEMENT_ROUTING_KEY =
            "abonnement.created";

    public static final String USERS_EXCHANGE =
            "users.exchange";

    public static final String USERS_QUEUE =
            "users.abonnements.queue";

    public static final String USERS_ROUTING_KEY =
            "utilisateur.deleted";

    @Bean
    public TopicExchange abonnementExchange() {
        return new TopicExchange(ABONNEMENT_EXCHANGE);
    }

    @Bean
    public Queue abonnementNotificationsQueue() {
        return new Queue(NOTIFICATIONS_QUEUE, true);
    }

    @Bean
    public Binding abonnementNotificationsBinding() {
        return BindingBuilder
                .bind(abonnementNotificationsQueue())
                .to(abonnementExchange())
                .with(ABONNEMENT_ROUTING_KEY);
    }

    @Bean
    public TopicExchange usersExchange() {
        return new TopicExchange(USERS_EXCHANGE);
    }

    @Bean
    public Queue usersAbonnementsQueue() {
        return new Queue(USERS_QUEUE, true);
    }

    @Bean
    public Binding usersAbonnementsBinding() {
        return BindingBuilder
                .bind(usersAbonnementsQueue())
                .to(usersExchange())
                .with(USERS_ROUTING_KEY);
    }
}
