package esprit.meteo.alertes;

import esprit.meteo.alertes.entity.*;
import esprit.meteo.alertes.repository.*;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AlerteService {

    private final AlerteRepository repo;

    public AlerteService(AlerteRepository repo) {
        this.repo = repo;
    }

    public List<Alerte> listerParVille(Long idVille) {
        return repo.findByIdVille(idVille);
    }

    public Alerte creer(Alerte a) {
        a.setId(null);
        a.setDateCreation(LocalDateTime.now());
        return repo.save(a);
    }
}