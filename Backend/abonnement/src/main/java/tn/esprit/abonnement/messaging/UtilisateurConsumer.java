package tn.esprit.abonnement.messaging;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.abonnement.config.RabbitMQConfig;
import tn.esprit.abonnement.event.UtilisateurEvent;
import tn.esprit.abonnement.repository.AbonnementRepository;
import tools.jackson.databind.json.JsonMapper;

@Component
public class UtilisateurConsumer {

    private final AbonnementRepository abonnementRepository;
    private final JsonMapper jsonMapper;

    public UtilisateurConsumer(
            AbonnementRepository abonnementRepository,
            JsonMapper jsonMapper) {

        this.abonnementRepository = abonnementRepository;
        this.jsonMapper = jsonMapper;
    }

    @Transactional
    @RabbitListener(queues = RabbitMQConfig.USERS_QUEUE)
    public void recevoirUtilisateurSupprime(Message message) {

        UtilisateurEvent event = jsonMapper.readValue(
                message.getBody(),
                UtilisateurEvent.class
        );

        if ("DELETE".equalsIgnoreCase(event.action())) {

            Long idUtilisateur =
                    Long.valueOf(event.idUtilisateur());

            abonnementRepository.deleteByIdUtilisateur(
                    idUtilisateur
            );

            System.out.println(
                    "Abonnements supprimes pour utilisateur : "
                            + idUtilisateur
            );
        }
    }
}