package esprit.meteo.alertes;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String ALERTE_QUEUE = "alerteQueue";

    @Bean
    public Queue alerteQueue() {
        return new Queue(ALERTE_QUEUE, true);
    }
}