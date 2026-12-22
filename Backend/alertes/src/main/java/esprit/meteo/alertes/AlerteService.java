package esprit.meteo.alertes;

import esprit.meteo.alertes.entity.*;
import esprit.meteo.alertes.repository.*;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AlerteService {

    private final AlerteRepository repo;
    private final AlerteProducer producer;

    public AlerteService(AlerteRepository repo, AlerteProducer producer) {
        this.repo = repo;
        this.producer = producer;
    }

    public List<Alerte> listerParVille(Long idVille) {
        return repo.findByIdVille(idVille);
    }

    public Alerte creer(Alerte a) {
        a.setId(null);
        a.setDateCreation(LocalDateTime.now());
        Alerte saved = repo.save(a);
        producer.envoyer("Nouvelle alerte : " + saved.getMessage());
        return saved;
    }
}