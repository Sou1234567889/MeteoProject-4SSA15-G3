package esprit.tn.prefrance.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String PREFERENCES_EXCHANGE =
            "preferences.exchange";

    public static final String PREFERENCES_QUEUE =
            "preferences.notifications.queue";

    public static final String PREFERENCES_ROUTING_KEY =
            "preferences.updated";

    public static final String USERS_EXCHANGE =
            "users.exchange";

    public static final String USERS_QUEUE =
            "users.preferences.queue";

    public static final String USERS_ROUTING_KEY =
            "utilisateur.deleted";

    @Bean
    public TopicExchange preferencesExchange() {
        return new TopicExchange(PREFERENCES_EXCHANGE);
    }

    @Bean
    public Queue preferencesQueue() {
        return new Queue(PREFERENCES_QUEUE, true);
    }

    @Bean
    public Binding preferencesBinding() {
        return BindingBuilder
                .bind(preferencesQueue())
                .to(preferencesExchange())
                .with(PREFERENCES_ROUTING_KEY);
    }

    @Bean
    public TopicExchange usersExchange() {
        return new TopicExchange(USERS_EXCHANGE);
    }

    @Bean
    public Queue usersQueue() {
        return new Queue(USERS_QUEUE, true);
    }

    @Bean
    public Binding usersBinding() {
        return BindingBuilder
                .bind(usersQueue())
                .to(usersExchange())
                .with(USERS_ROUTING_KEY);
    }
}
