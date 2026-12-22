package esprit.meteo.alertes;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class AlerteProducer {

    private final RabbitTemplate rabbitTemplate;

    public AlerteProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyer(String message) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.ALERTE_QUEUE, message);
        System.out.println("Message envoyé à RabbitMQ : " + message);
    }
}