import esprit.tn.prefrance.config.RabbitMQConfig;
import esprit.tn.prefrance.event.UtilisateurEvent;

import esprit.tn.prefrance.repositories.IFavori;
import esprit.tn.prefrance.repositories.IParameter;
import esprit.tn.prefrance.repositories.IPreferenceUtilisateur;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@Slf4j
public class UtilisateurConsumer {

    private final ObjectMapper objectMapper;

    private final IPreferenceUtilisateur preferenceRepository;

    private final IFavori favoriRepository;

    private final IParameter parametreRepository;

    @RabbitListener(queues = RabbitMQConfig.USERS_QUEUE)
    public void recevoirUtilisateur(Message message) {

        try {

            UtilisateurEvent event =
                    objectMapper.readValue(
                            message.getBody(),
                            UtilisateurEvent.class
                    );

            String idUtilisateur =
                    event.getIdUtilisateur();

            if (idUtilisateur == null ||
                    idUtilisateur.isBlank()) {

                throw new IllegalArgumentException(
                        "Identifiant utilisateur obligatoire");
            }

            if ("DELETE".equals(event.getAction())) {

                preferenceRepository
                        .deleteByIdUtilisateur(idUtilisateur);

                favoriRepository
                        .deleteByIdUtilisateur(idUtilisateur);

                parametreRepository
                        .deleteByIdUtilisateur(idUtilisateur);

                log.info(
                        "Donnees utilisateur {} supprimees",
                        idUtilisateur
                );
            }

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Erreur traitement utilisateur", e);
        }
    }
}