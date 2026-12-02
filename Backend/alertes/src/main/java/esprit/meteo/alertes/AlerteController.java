package esprit.meteo.alertes;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/alertes")
public class AlerteController {

    private final AlerteRepository repo;

    public AlerteController(AlerteRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Alerte> lister(@RequestParam Long idVille) {
        return repo.findByIdVille(idVille);
    }

    @PostMapping
    public ResponseEntity<Alerte> creer(@Valid @RequestBody Alerte a) {
        a.setDateCreation(LocalDateTime.now());
        return ResponseEntity.status(201).body(repo.save(a));
    }
}