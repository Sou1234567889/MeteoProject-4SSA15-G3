package tn.esprit.abonnement.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import tn.esprit.abonnement.config.RabbitMQConfig;

/** Publie un message texte dans abonnementQueue (exchange par defaut). */
@Service
public class AbonnementProducer {

    private static final Logger log = LoggerFactory.getLogger(AbonnementProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public AbonnementProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerNotification(String message) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.ABONNEMENT_QUEUE, message);
            System.out.println("Notification envoyee a RabbitMQ : " + message);
        } catch (AmqpException e) {
            // RabbitMQ arrete : l'abonnement reste enregistre, seule la notification est perdue.
            log.warn("RabbitMQ indisponible, notification non envoyee : {}", e.getMessage());
        }
    }
}
