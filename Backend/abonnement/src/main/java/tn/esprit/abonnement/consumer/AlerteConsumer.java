package tn.esprit.abonnement.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.abonnement.config.RabbitMQConfig;
import tn.esprit.abonnement.dto.AbonnementResponse;
import tn.esprit.abonnement.dto.AlerteEvent;
import tn.esprit.abonnement.service.AbonnementService;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Ecoute les alertes publiees par le service Alertes et affiche, dans la console,
 * les abonnes ACTIFS de la ville concernee.
 */
@Service
public class AlerteConsumer {

    private static final Logger log = LoggerFactory.getLogger(AlerteConsumer.class);

    private final AbonnementService abonnementService;
    private final JsonMapper mapper = JsonMapper.builder().build();

    public AlerteConsumer(AbonnementService abonnementService) {
        this.abonnementService = abonnementService;
    }

    @RabbitListener(queues = RabbitMQConfig.ABONNEMENT_ALERTES_QUEUE)
    public void recevoirAlerte(Message message) {
        String json = new String(message.getBody(), StandardCharsets.UTF_8);
        AlerteEvent alerte;
        try {
            alerte = mapper.readValue(json, AlerteEvent.class);
        } catch (JacksonException e) {
            // Message illisible : on l'ignore au lieu de le relivrer en boucle.
            log.warn("Alerte illisible ignoree : {}", json);
            return;
        }

        List<AbonnementResponse> abonnes = abonnementService.findActifsParVille(alerte.idVille());

        System.out.println("===========================");
        System.out.println("   NOUVELLE ALERTE RECUE   ");
        System.out.println("===========================");
        System.out.println("Alerte " + alerte.idAlerte() + " (" + alerte.severite() + ") ville "
                + alerte.idVille() + " : " + alerte.message());
        if (abonnes.isEmpty()) {
            System.out.println("Aucun abonne actif pour cette ville.");
        } else {
            System.out.println(abonnes.size() + " abonne(s) actif(s) a prevenir :");
            abonnes.forEach(a -> System.out.println("  - utilisateur " + a.idUtilisateur()
                    + " (categorie " + a.categorie() + ")"));
        }
        System.out.println("===========================");
    }
}
