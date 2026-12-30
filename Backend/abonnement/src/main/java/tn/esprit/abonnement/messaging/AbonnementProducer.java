package tn.esprit.abonnement.messaging;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import tn.esprit.abonnement.config.RabbitMQConfig;
import tn.esprit.abonnement.event.AbonnementEvent;
import tools.jackson.databind.json.JsonMapper;

@Component
public class AbonnementProducer {

    private final RabbitTemplate rabbitTemplate;
    private final JsonMapper jsonMapper;

    public AbonnementProducer(
            RabbitTemplate rabbitTemplate,
            JsonMapper jsonMapper) {

        this.rabbitTemplate = rabbitTemplate;
        this.jsonMapper = jsonMapper;
    }

    public void publierAbonnementCree(AbonnementEvent event) {

        byte[] body = jsonMapper.writeValueAsBytes(event);

        MessageProperties properties = new MessageProperties();

        properties.setContentType(
                MessageProperties.CONTENT_TYPE_JSON
        );

        properties.setDeliveryMode(
                MessageDeliveryMode.PERSISTENT
        );

        Message message = new Message(body, properties);

        rabbitTemplate.send(
                RabbitMQConfig.ABONNEMENT_EXCHANGE,
                RabbitMQConfig.ABONNEMENT_ROUTING_KEY,
                message
        );

        System.out.println(
                "Evenement abonnement.created publie : "
                        + event.idAbonnement()
        );
    }
}