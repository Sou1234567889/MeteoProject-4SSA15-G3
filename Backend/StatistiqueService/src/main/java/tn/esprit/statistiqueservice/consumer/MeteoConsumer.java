package tn.esprit.statistiqueservice.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.statistiqueservice.config.RabbitMQConfig;
import tn.esprit.statistiqueservice.event.MeteoEvent;
import tn.esprit.statistiqueservice.dto.StatistiqueVilleRequest;
import tn.esprit.statistiqueservice.enums.TypePeriode;
import tn.esprit.statistiqueservice.services.IStatistiqueService;

@Service
@RequiredArgsConstructor
public class MeteoConsumer {

    private final ObjectMapper objectMapper;
    private final IStatistiqueService statistiqueService;

    @RabbitListener(queues = RabbitMQConfig.STATISTIQUES_QUEUE)
    public void recevoirMeteo(Message message) throws Exception {

        MeteoEvent event = objectMapper.readValue(
                message.getBody(),
                MeteoEvent.class
        );

        System.out.println("===== METEO EVENT RECU =====");
        System.out.println("Ville : " + event.getIdVille());
        System.out.println("Temperature : " + event.getTemperature());

        StatistiqueVilleRequest request =
                StatistiqueVilleRequest.builder()
                        .idVille(event.getIdVille())
                        .periode(TypePeriode.JOUR)
                        .tempMoyenne(event.getTemperature())
                        .tempMin(event.getTemperature())
                        .tempMax(event.getTemperature())
                        .cumulPluie(0.0)
                        .build();

        statistiqueService.ajouterStatistiqueVille(request);

        System.out.println("Statistique sauvegardee dans MongoDB !");
        System.out.println("============================");
    }
}