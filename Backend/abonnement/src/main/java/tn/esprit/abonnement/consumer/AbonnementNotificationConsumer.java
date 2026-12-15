package tn.esprit.abonnement.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.abonnement.config.RabbitMQConfig;

/**
 * Consumer de abonnementQueue : lit les messages publies par AbonnementProducer
 * a chaque nouvel abonnement et les affiche dans la console.
 *
 * Chemin complet : POST /api/abonnements -> AbonnementService.create()
 *   -> AbonnementProducer (convertAndSend) -> abonnementQueue -> ce consumer.
 * Le traitement est asynchrone : la reponse 201 part sans attendre ce consumer.
 */
@Service
public class AbonnementNotificationConsumer {

    @RabbitListener(queues = RabbitMQConfig.ABONNEMENT_QUEUE)
    public void recevoirNotification(String message) {
        System.out.println("Message recu depuis RabbitMQ : " + message);
    }
}
