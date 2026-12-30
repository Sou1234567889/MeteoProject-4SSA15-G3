package esprit.meteo.alertes.producer;

import esprit.meteo.alertes.config.RabbitMQConfig;
import esprit.meteo.alertes.event.AlerteEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Service
@RequiredArgsConstructor
public class AlerteProducer {

    private final RabbitTemplate rabbitTemplate;

    private final JsonMapper mapper =
            JsonMapper.builder().build();

    public void envoyerAlerte(AlerteEvent event) {

        Message message = MessageBuilder
                .withBody(mapper.writeValueAsBytes(event))
                .setContentType("application/json")
                .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                .build();

        rabbitTemplate.send(
                RabbitMQConfig.ALERTE_EXCHANGE,
                RabbitMQConfig.ALERTE_ROUTING_KEY,
                message
        );

        System.out.println(
                "Evenement alerte publie : "
                        + event.getIdAlerte()
        );
    }
}