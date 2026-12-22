package tn.esprit.meteoservice.producer;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import tn.esprit.meteoservice.config.RabbitMQConfig;
import tn.esprit.meteoservice.event.MeteoEvent;

@Service
@RequiredArgsConstructor
public class MeteoProducer {

    private final RabbitTemplate rabbitTemplate;

    public void envoyerMeteo(MeteoEvent event) {

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.ROUTING_KEY,
                event
        );

        System.out.println(
                "Evenement meteo envoye : " + event.getIdVille()
        );
    }
}