package esprit.meteo.alertes;

import esprit.meteo.alertes.entity.*;
import esprit.meteo.alertes.repository.*;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class SeuilAlerteService {

    private final SeuilAlerteRepository repo;

    public SeuilAlerteService(SeuilAlerteRepository repo) {
        this.repo = repo;
    }

    public Optional<SeuilAlerte> modifier(Long id, SeuilAlerte s) {
        if (!repo.existsById(id)) {
            return Optional.empty();
        }
        s.setId(id);
        return Optional.of(repo.save(s));
    }
}