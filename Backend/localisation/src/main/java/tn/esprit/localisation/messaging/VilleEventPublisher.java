package tn.esprit.localisation.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import tn.esprit.localisation.config.RabbitMqConfig;
import tn.esprit.localisation.entity.Ville;
import tn.esprit.localisation.event.VilleCreeeEvent;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.UUID;

/**
 * Publishes localisation events to RabbitMQ.
 * Only this class knows about the broker and the JSON format.
 */

@Slf4j
@Component
@RequiredArgsConstructor
public class VilleEventPublisher {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private final RabbitTemplate rabbitTemplate;

    public void publishVilleCreee(Ville ville) {
        VilleCreeeEvent event = new VilleCreeeEvent(
                UUID.randomUUID().toString(),
                Instant.now().toString(),
                ville.getId(),
                ville.getNom(),
                ville.getRegion().getId(),
                ville.getRegion().getNom(),
                ville.getRegion().getPays().getNom(),
                ville.getLatitude(),
                ville.getLongitude());

        String payload = JSON.writeValueAsString(event);

        rabbitTemplate.convertAndSend(RabbitMqConfig.EXCHANGE, RabbitMqConfig.VILLE_CREEE_KEY, payload, message -> {
            message.getMessageProperties().setContentType("application/json");
            message.getMessageProperties().setContentEncoding("UTF-8");
            message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
            message.getMessageProperties().setMessageId(event.eventId());
            message.getMessageProperties().setType("ville.creee");
            return message;
        });

        log.info("Evenement publie: ville.creee id={} nom={}", event.villeId(), event.nom());
    }
}
