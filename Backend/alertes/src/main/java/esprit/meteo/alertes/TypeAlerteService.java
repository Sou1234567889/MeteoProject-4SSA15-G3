package esprit.meteo.alertes;

import esprit.meteo.alertes.entity.*;
import esprit.meteo.alertes.repository.*;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TypeAlerteService {

    private final TypeAlerteRepository repo;

    public TypeAlerteService(TypeAlerteRepository repo) {
        this.repo = repo;
    }

    public List<TypeAlerte> lister() {
        return repo.findAll();
    }
}