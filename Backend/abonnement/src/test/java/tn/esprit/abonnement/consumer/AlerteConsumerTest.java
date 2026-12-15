package tn.esprit.abonnement.consumer;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import tn.esprit.abonnement.service.AbonnementService;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AlerteConsumerTest {

    private final AbonnementService service = mock(AbonnementService.class);
    private final AlerteConsumer consumer = new AlerteConsumer(service);

    private static Message json(String body) {
        return new Message(body.getBytes(StandardCharsets.UTF_8), new MessageProperties());
    }

    @Test
    void alerteValide_chercheLesAbonnesActifsDeLaVille() {
        when(service.findActifsParVille(5L)).thenReturn(List.of());
        String alerte = """
                {"idAlerte":1,"idVille":5,"idTypeAlerte":1,"message":"Orage",
                 "severite":"CRITIQUE","dateCreation":"2026-12-10T16:28:07","champInconnu":"ignore"}
                """;

        consumer.recevoirAlerte(json(alerte));

        verify(service).findActifsParVille(5L);
    }

    @Test
    void messageIllisible_estIgnoreSansException() {
        assertThatCode(() -> consumer.recevoirAlerte(json("pas du json")))
                .doesNotThrowAnyException();
        verify(service, never()).findActifsParVille(any());
    }
}
