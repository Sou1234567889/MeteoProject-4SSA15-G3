package tn.esprit.abonnement.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration RabbitMQ du service Abonnement.
 *
 * Producer : abonnementQueue recoit un message texte a chaque abonnement cree.
 * Consumer : alerte.abonnements.queue recoit une copie de chaque alerte publiee
 *            par le service Alertes (exchange alerte.exchange, cle alerte.created).
 *            Cette file est propre a Abonnement : la file alerte.notifications.queue
 *            du service Notifications n'est pas touchee et recoit toujours ses messages.
 */
@Configuration
public class RabbitMQConfig {

    // Producer : notification des nouveaux abonnements
    public static final String ABONNEMENT_QUEUE = "abonnementQueue";

    // Consumer : alertes publiees par le service Alertes
    public static final String ALERTE_EXCHANGE = "alerte.exchange";
    public static final String ALERTE_ROUTING_KEY = "alerte.created";
    public static final String ABONNEMENT_ALERTES_QUEUE = "alerte.abonnements.queue";

    @Bean
    public Queue abonnementQueue() {
        return new Queue(ABONNEMENT_QUEUE, true);
    }

    /** Meme declaration que dans le service Alertes : RabbitMQ la reutilise si elle existe deja. */
    @Bean
    public TopicExchange alerteExchange() {
        return new TopicExchange(ALERTE_EXCHANGE);
    }

    @Bean
    public Queue abonnementAlertesQueue() {
        return new Queue(ABONNEMENT_ALERTES_QUEUE, true);
    }

    @Bean
    public Binding abonnementAlertesBinding() {
        return BindingBuilder
                .bind(abonnementAlertesQueue())
                .to(alerteExchange())
                .with(ALERTE_ROUTING_KEY);
    }
}
