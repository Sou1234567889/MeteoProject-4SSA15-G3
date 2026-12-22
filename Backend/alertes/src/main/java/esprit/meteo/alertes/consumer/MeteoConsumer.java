package esprit.meteo.alertes.consumer;

import esprit.meteo.alertes.config.RabbitMQConfig;
import esprit.meteo.alertes.event.MeteoEvent;
import esprit.meteo.alertes.service.DetectionAlerteService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Service
@RequiredArgsConstructor
public class MeteoConsumer {

    private final JsonMapper mapper =
            JsonMapper.builder().build();

    private final DetectionAlerteService detectionAlerteService;

    @RabbitListener(queues = RabbitMQConfig.ALERTES_QUEUE)
    public void recevoirMeteo(Message message) {

        MeteoEvent event = mapper.readValue(
                message.getBody(), MeteoEvent.class);

        System.out.println("Evenement meteo recu !");
        System.out.println("Ville : " + event.getIdVille());
        System.out.println("Temperature : " + event.getTemperature());
        System.out.println("Vent : " + event.getVitesseVent());
        System.out.println("Condition : " + event.getCondition());

        detectionAlerteService.detecterAlertes(event);
    }
}