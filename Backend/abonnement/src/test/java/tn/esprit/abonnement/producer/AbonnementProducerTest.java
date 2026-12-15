package tn.esprit.abonnement.producer;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import tn.esprit.abonnement.config.RabbitMQConfig;

import java.net.ConnectException;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AbonnementProducerTest {

    private final RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
    private final AbonnementProducer producer = new AbonnementProducer(rabbitTemplate);

    @Test
    void envoyerNotification_publieDansAbonnementQueue() {
        producer.envoyerNotification("Nouvel abonnement : test");

        verify(rabbitTemplate).convertAndSend(RabbitMQConfig.ABONNEMENT_QUEUE, "Nouvel abonnement : test");
    }

    @Test
    void envoyerNotification_rabbitMQArrete_neLevePasDException() {
        doThrow(new AmqpConnectException(new ConnectException("Connection refused")))
                .when(rabbitTemplate).convertAndSend(eq(RabbitMQConfig.ABONNEMENT_QUEUE), any(Object.class));

        assertThatCode(() -> producer.envoyerNotification("test")).doesNotThrowAnyException();
    }
}
