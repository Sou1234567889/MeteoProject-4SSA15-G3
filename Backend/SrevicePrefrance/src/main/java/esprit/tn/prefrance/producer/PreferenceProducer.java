package esprit.tn.prefrance.producer;
import esprit.tn.prefrance.config.RabbitMQConfig;
import esprit.tn.prefrance.event.PreferenceEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@Slf4j
public class PreferenceProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public void envoyerPreference(PreferenceEvent event) {

        try {
            byte[] json = objectMapper.writeValueAsBytes(event);

            MessageProperties properties =
                    new MessageProperties();

            properties.setContentType("application/json");

            Message message = new Message(json, properties);

            rabbitTemplate.send(
                    RabbitMQConfig.PREFERENCES_EXCHANGE,
                    RabbitMQConfig.PREFERENCES_ROUTING_KEY,
                    message
            );

            log.info("Preference envoyee : {}",
                    event.getIdUtilisateur());

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Erreur publication preference", e);
        }
    }
}