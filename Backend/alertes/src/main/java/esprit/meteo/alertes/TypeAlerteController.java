package esprit.meteo.alertes;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/types-alerte")
public class TypeAlerteController {

    private final TypeAlerteRepository repo;

    public TypeAlerteController(TypeAlerteRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<TypeAlerte> lister() {
        return repo.findAll();
    }
}