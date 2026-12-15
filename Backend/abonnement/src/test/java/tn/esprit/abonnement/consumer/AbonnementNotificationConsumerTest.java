package tn.esprit.abonnement.consumer;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.assertj.core.api.Assertions.assertThat;

class AbonnementNotificationConsumerTest {

    @Test
    void recevoirNotification_afficheLeMessage() {
        PrintStream original = System.out;
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        System.setOut(new PrintStream(sortie));
        try {
            new AbonnementNotificationConsumer().recevoirNotification("Nouvel abonnement : test");
        } finally {
            System.setOut(original);
        }

        assertThat(sortie.toString()).contains("Message recu depuis RabbitMQ : Nouvel abonnement : test");
    }
}
