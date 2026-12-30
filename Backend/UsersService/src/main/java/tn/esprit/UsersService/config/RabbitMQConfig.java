package tn.esprit.UsersService.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String USERS_EXCHANGE =
            "users.exchange";

    public static final String USER_CREATED_ROUTING_KEY =
            "utilisateur.created";

    public static final String USER_DELETED_ROUTING_KEY =
            "utilisateur.deleted";

    public static final String NOTIFICATIONS_QUEUE =
            "users.notifications.queue";

    @Bean
    public TopicExchange usersExchange() {
        return new TopicExchange(USERS_EXCHANGE);
    }

    @Bean
    public Queue usersNotificationsQueue() {
        return new Queue(NOTIFICATIONS_QUEUE, true);
    }

    @Bean
    public Binding usersNotificationsBinding() {

        return BindingBuilder
                .bind(usersNotificationsQueue())
                .to(usersExchange())
                .with(USER_CREATED_ROUTING_KEY);
    }
}