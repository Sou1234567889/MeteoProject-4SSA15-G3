package tn.esprit.UsersService.messaging;


import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import tn.esprit.UsersService.config.RabbitMQConfig;
import tn.esprit.UsersService.event.UtilisateurEvent;
import tools.jackson.databind.json.JsonMapper;

@Component
public class UtilisateurProducer {

    private final RabbitTemplate rabbitTemplate;
    private final JsonMapper jsonMapper;

    public UtilisateurProducer(
            RabbitTemplate rabbitTemplate,
            JsonMapper jsonMapper) {

        this.rabbitTemplate = rabbitTemplate;
        this.jsonMapper = jsonMapper;
    }

    // Evenement creation utilisateur
    public void publierUtilisateurCree(Long idUtilisateur) {

        UtilisateurEvent event = new UtilisateurEvent(
                String.valueOf(idUtilisateur),
                "CREATE"
        );

        publier(
                RabbitMQConfig.USER_CREATED_ROUTING_KEY,
                event
        );
    }

    // Evenement suppression utilisateur
    public void publierUtilisateurSupprime(Long idUtilisateur) {

        UtilisateurEvent event = new UtilisateurEvent(
                String.valueOf(idUtilisateur),
                "DELETE"
        );

        publier(
                RabbitMQConfig.USER_DELETED_ROUTING_KEY,
                event
        );
    }

    private void publier(
            String routingKey,
            UtilisateurEvent event) {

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
                RabbitMQConfig.USERS_EXCHANGE,
                routingKey,
                message
        );

        System.out.println(
                "Evenement " + routingKey
                        + " publie pour utilisateur : "
                        + event.idUtilisateur()
        );
    }
}
